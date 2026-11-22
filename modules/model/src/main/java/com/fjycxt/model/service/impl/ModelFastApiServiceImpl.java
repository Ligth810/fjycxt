package com.fjycxt.model.service.impl;

import com.fjycxt.basedata.service.PredictCountService;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.utils.DateUtils;
import com.fjycxt.model.pojo.dto.CrawlerDto;
import com.fjycxt.model.pojo.dto.PredictDto;
import com.fjycxt.model.pojo.dto.RealAndPredictDto;
import com.fjycxt.basedata.pojo.vo.housingPrice.GetMonthsXlVo;
import com.fjycxt.model.pojo.vo.CrawlerVo;
import com.fjycxt.model.pojo.vo.ModelDetailsVo;
import com.fjycxt.model.pojo.vo.ModelMetricsVo;
import com.fjycxt.model.pojo.vo.PredictVo;
import com.fjycxt.model.service.ModelFastApiService;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.prize.utils.PointUtil;
import com.fjycxt.user.mapper.UserTypeMapper;
import com.fjycxt.user.pojo.entity.UserTypeDo;
import jakarta.annotation.Resource;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
@Transactional
public class ModelFastApiServiceImpl implements ModelFastApiService {

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private PredictCountService predictCountService;

    private final RestTemplate restTemplate = new RestTemplate();

    private final String pythonUrl = "http://172.20.10.5:8000";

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
                    pythonUrl + "/predict",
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
                    pythonUrl + "/crawl",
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

    @Override
    public ModelMetricsVo getModelMetrics(RealAndPredictDto realAndPredictDto) {
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 创建请求实体
            HttpEntity<RealAndPredictDto> requestEntity = new HttpEntity<>(realAndPredictDto, headers);

            // 发送POST请求，接收数组响应
            ResponseEntity<ModelMetricsVo> response = restTemplate.postForEntity(
                    pythonUrl + "/real_predict/metrics",
                    requestEntity,
                    ModelMetricsVo.class
            );

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("模型指标评估服务返回错误: " + response.getStatusCode());
            }

            // 将数组转换为List
            ModelMetricsVo result = response.getBody();
            if (result == null) {
                throw new RuntimeException("模型指标评估结果为空");
            }

            return result;
        } catch (RestClientException e) {
            throw new RuntimeException("模型指标评估服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public List<ModelDetailsVo> getModelDetails(RealAndPredictDto realAndPredictDto) {
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 创建请求实体
            HttpEntity<RealAndPredictDto> requestEntity = new HttpEntity<>(realAndPredictDto, headers);

            // 发送POST请求，接收数组响应
            ResponseEntity<ModelDetailsVo[]> response = restTemplate.postForEntity(
                    pythonUrl + "/real_predict/details",
                    requestEntity,
                    ModelDetailsVo[].class
            );

            // 检查响应状态
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("模型预测明细服务返回错误: " + response.getStatusCode());
            }

            // 将数组转换为List
            ModelDetailsVo[] resultArray = response.getBody();
            if (resultArray == null) {
                throw new RuntimeException("模型预测明细结果为空");
            }

            List<ModelDetailsVo> result = Arrays.asList(resultArray);
            return result;
        } catch (RestClientException e) {
            throw new RuntimeException("模型预测明细服务调用失败: " + e.getMessage());
        }
    }


    @Async
    protected void logInsert(PredictDto dto){
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id= (Long) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        String logStr;
        if (dto.getCounty().equals("全部")){
            String region= dto.getProvince()+"-"+dto.getCity();
            logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+ username +
                    "预测了"+"["+region+"]"+"未来"+ dto.getMonths()+"个月的"+"房价走势";
            predictCountService.insertPredictCount(region);
        } else if (dto.getTown().equals("全部")){
            String region= dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty();
            logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+ username +
                    "预测了"+"["+region+"]"+"未来"+ dto.getMonths()+"个月的"+"房价走势";
            predictCountService.insertPredictCount(region);
        } else {
            String region= dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty()+"-"+dto.getTown();
            logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+ username +
                    "预测了"+"["+region+"]"+"未来"+ dto.getMonths()+"个月的"+"房价走势";
            predictCountService.insertPredictCount(region);
        }
        logUtils.insertLog(id,username,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "predict", LogRateEnum.INFO.getRate());
        PointUtil.tryAddPoint(id);
    }
}
