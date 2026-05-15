package com.fjycxt.service.impl;

import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.model.CrawlerDto;
import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.fj.GetMonthsXlVo;
import com.fjycxt.pojo.Vo.model.CrawlerVo;
import com.fjycxt.pojo.Vo.model.PredictVo;
import com.fjycxt.service.ModelFastApiService;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional
public class ModelFastApiServiceImpl implements ModelFastApiService {

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserTypeMapper userTypeMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    private final String predictUrl = "http://localhost:8000";

    private final String crawlerUrl = "http://localhost:8001";

    @Override
    public List<PredictVo> predict(PredictDto predictDto) {
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 创建请求实体
            HttpEntity<PredictDto> requestEntity = new HttpEntity<>(predictDto, headers);

            // 发送POST请求，接收数组响应
            ResponseEntity<PredictVo[]> response = restTemplate.postForEntity(
                    predictUrl + "/predict",
                    requestEntity,
                    PredictVo[].class
            );

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("预测服务返回错误: " + response.getStatusCode());
            }

            // 将数组转换为List
            PredictVo[] resultArray = response.getBody();
            if (resultArray == null) {
                throw new RuntimeException("预测结果为空");
            }

            List<PredictVo> result = Arrays.asList(resultArray);
            logInsert(predictDto);
            return result;
        } catch (RestClientException e) {
            throw new RuntimeException("预测服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public List<GetMonthsXlVo> getMonthsXl() {
        List<GetMonthsXlVo> list = new ArrayList<>();
        // 可以随时增删改
        List<Integer> monthList = Arrays.asList(1, 3, 6, 9, 12,18,24);
        for (Integer month : monthList) {
            GetMonthsXlVo vo = new GetMonthsXlVo();
            vo.setName("未来" + month + "个月");
            vo.setMonths(month);
            list.add(vo);
        }
        return list;
    }

    @Override
    public List<CrawlerVo> crawler(CrawlerDto dto) {
        // 比较年份和月份是否有效
        if (dto.getStart_year() > dto.getEnd_year() || (dto.getStart_year().equals(dto.getEnd_year()) && dto.getStart_month() > dto.getEnd_month())) {
            throw new RuntimeException("开始年月不能大于结束年月");
        }
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 创建请求实体
            HttpEntity<CrawlerDto> requestEntity = new HttpEntity<>(dto, headers);

            // 发送POST请求，接收数组响应
            ResponseEntity<CrawlerVo[]> response = restTemplate.postForEntity(
                    crawlerUrl + "/crawl",
                    requestEntity,
                    CrawlerVo[].class
            );

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("预测服务返回错误: " + response.getStatusCode());
            }

            // 将数组转换为List
            CrawlerVo[] resultArray = response.getBody();
            if (resultArray == null) {
                throw new RuntimeException("爬虫结果为空");
            }

            List<CrawlerVo> result = Arrays.asList(resultArray);
            return result;
        } catch (RestClientException e) {
            throw new RuntimeException("爬虫服务调用失败: " + e.getMessage());
        }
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
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+username  + "预测了"+"["+dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty()+"-"+dto.getTown()+"]"+"未来"+dto.getMonths()+"个月的"+"房价走势";
        logUtils.insertLog(id,username,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "predict");
    }
}
