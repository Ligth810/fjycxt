package com.fjycxt.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fjycxt.common.python.PythonConfig;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.model.PredictVo;
import com.fjycxt.service.ModelService;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class ModelServiceImpl implements ModelService {

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private PythonConfig pythonConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<PredictVo> predict(PredictDto predictDto) {
        // 验证配置
        if (!pythonConfig.isEnabled()) {
            throw new RuntimeException("预测服务未启用");
        }
        File scriptFile = new File(pythonConfig.getScriptPath());
        if (!scriptFile.exists()) {
            throw new RuntimeException("预测脚本文件不存在: " + pythonConfig.getScriptPath());
        }
        Process process = null;
        try {
            // 启动进程
            process = startProcess(predictDto);

            // 写入参数
            writeParameters(process, predictDto);

            // 读取结果
            String result = readResult(process);

            // 等待完成
            if (!process.waitFor(pythonConfig.getTimeoutSeconds(), TimeUnit.SECONDS)) {
                throw new RuntimeException("预测服务执行超时");
            }

            // 检查退出码
            if (process.exitValue() != 0) {
                throw new RuntimeException("预测服务执行失败，退出码: " + process.exitValue());
            }
            logInsert(predictDto);
            // 解析结果
            return parseResult(result);
        } catch (Exception e) {
            throw new RuntimeException("预测失败: " + e.getMessage());
        } finally {
            killProcess(process);
        }
    }

    private Process startProcess(PredictDto dto) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                pythonConfig.getInterpreter(),
                pythonConfig.getScriptPath()
        );

        File scriptFile = new File(pythonConfig.getScriptPath());
        pb.directory(scriptFile.getParentFile());
        pb.environment().put("PYTHONIOENCODING", "utf-8");
        pb.redirectErrorStream(true);
        return pb.start();
    }

    private void writeParameters(Process process, PredictDto dto) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {
            writer.write(dto.getProvince()); writer.newLine();
            writer.write(dto.getCity()); writer.newLine();
            writer.write(nullToEmpty(dto.getCounty())); writer.newLine();
            writer.write(nullToEmpty(dto.getTown())); writer.newLine();
            writer.write(String.valueOf(dto.getMonths())); writer.newLine();
            writer.flush();
        }
    }

    private String readResult(Process process) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
        }
        return output.toString();
    }

    private List<PredictVo> parseResult(String json) {
        try {
            // 检查错误
            if (json.contains("error")) {
                Map<String, String> error = objectMapper.readValue(json,
                        new TypeReference<Map<String, String>>() {});
                throw new RuntimeException(error.get("error"));
            }

            // 解析结果
            List<Map<String, Object>> list = objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
            List<PredictVo> result = new ArrayList<>();
            for (Map<String, Object> item : list) {
                PredictVo vo = new PredictVo();
                vo.setYear((Integer) item.get("year"));
                vo.setMonth((Integer) item.get("month"));
                vo.setPrice(getDouble(item.get("price")));
                vo.setChangeRate(getDouble(item.get("change")));
                vo.setTotalChange(getDouble(item.get("totalChange")));
                vo.setType((String) item.get("type"));
                result.add(vo);
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("解析失败: " + e.getMessage());
        }
    }

    private Double getDouble(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        if (obj instanceof String) {
            try { return Double.parseDouble((String) obj); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private void killProcess(Process process) {
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
        }
    }

    private String nullToEmpty(String str) {
        return str != null ? str : "";
    }

    private void logInsert(PredictDto dto){
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        String logStr = "[" + formattedTime + "]" + userType.getTypeName()+username  + "预测了"+"["+dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty()+"-"+dto.getTown()+"]"+"未来"+dto.getMonths()+"个月的"+"房价走势";
        logUtils.insertLog(id,username,logStr, userType.getTypeDm(), userType.getTypeName(), "predict");
    }
}