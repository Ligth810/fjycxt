package com.fjycxt.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.common.tencentDW.TencentDWEnum;
import com.fjycxt.common.tencentDW.TencentDWProperties;
import com.fjycxt.mapper.FjMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.fj.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.fj.GetJgqjzbVo;
import com.fjycxt.pojo.Vo.fj.GetMostHeightFjAreaVo;
import com.fjycxt.pojo.Vo.fj.TencentDWFWVo;
import com.fjycxt.service.FjService;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class FjServiceImpl implements FjService{

    @Resource
    private LogUtils logUtils;

    @Resource
    private FjMapper fjMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private TencentDWProperties tencentDWProperties;

    @Resource
    private WebClient webClient;

    @Override
    public Result<String> addFj(AddFjDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法添加");
        }
        FjDo fjOne = fjMapper.getFj(dto);
        if (fjOne != null) {
            return Result.error("该地区本月份已有数据");
        }
        String uuid = UUID.randomUUID().toString();
        FjDo fj=new FjDo();
        fj.setId(uuid);
        BeanUtils.copyProperties(dto, fj);
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+username  + "添加"+"["+dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty()+"-"+dto.getTown()+"-"+dto.getYear()+"年"+dto.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(id,username,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system");
        fjMapper.insert(fj);
        return Result.success("添加成功");
    }

    @Override
    public Result<String> deleteFj(String id) {
        FjDo fj = fjMapper.selectById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+"删除"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system");
        fj.setDeleted(1L);
        fjMapper.updateById(fj);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> CdDeleteFj(String id) {
        FjDo fj = fjMapper.selectById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+"彻底删除"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system");
        fjMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> recoverFj(String id) {
        FjDo fj = fjMapper.selectById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+"恢复房价"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system");
        fj.setDeleted(0L);
        fjMapper.updateById(fj);
        return Result.success("恢复成功");
    }

    @Override
    public Result<String> updateFj(UpdateFjDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法修改");
        }
        FjDo fj = fjMapper.selectById(dto.getId());
        BeanUtils.copyProperties(dto, fj);
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + userTypeAdmin.getTypeName()+"修改"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system");
        fjMapper.updateById(fj);
        return Result.success("修改成功");
    }

//    @Override
//    public Page<FjDo> getFjPageList(PageParam pageParam, GetFjPageListDto dto) {
//        if(pageParam == null){
//            List<FjDo> list=fjMapper.getFjPageList(dto);
//            Page<FjDo> page = new Page<>();
//            page.setRecords(list);
//            return page;
//        }
//        return fjMapper.getFjPageList(pageParam.build(), dto);
//    }

    @Override
    public Page<FjDo> getFjPageList(PageDto pageDto, GetFjPageListDto dto) {
        if(pageDto == null){
            List<FjDo> list=fjMapper.getFjPageList(dto);
            Page<FjDo> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return fjMapper.getFjPageList(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()), dto);
    }

    @Override
    public List<String> getDropdownData(String province, String city, String county) {
        if (StringUtils.isBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return fjMapper.getProvinces();
        } else if (StringUtils.isNotBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return fjMapper.getCities(province);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isBlank(county)) {
            return fjMapper.getCounties(province, city);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isNotBlank(county)) {
            return fjMapper.getTowns(province, city, county);
        } else {
            throw new IllegalArgumentException("请按照省、市、县的顺序选择");
        }
    }

    @Override
    public List<GetMostHeightFjAreaVo> getMostHeightFjArea(String year, String month) {
        // 1. 调用Mapper查询数据
        List<GetMostHeightFjAreaVo> list = fjMapper.getMostHeightFjArea(year, month);
        // 2. 如果查询结果为空，返回空列表
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        // 3. 遍历处理每条数据，将"全部"替换为空字符串
        for (GetMostHeightFjAreaVo vo : list) {

            // 处理县区
            if ("全部".equals(vo.getCounty())) {
                vo.setCounty("");
            }
            // 处理乡镇
            if ("全部".equals(vo.getTown())) {
                vo.setTown("");
            }
        }
        return list;
    }

    @Override
    public Result<String> batchSaveCrawlerData(List<CrawlerDataDto> dto) {
        if (CollectionUtils.isEmpty(dto)) {
            return Result.error("批量保存数据为空");
        }
        List<FjDo> fjDataList = dto.stream()
                .map(this::convertToFjData)
                .collect(Collectors.toList());
        fjMapper.batchSaveCrawlerData(fjDataList);
        return Result.success("批量保存成功");
    }

    private FjDo convertToFjData(CrawlerDataDto dto) {
        FjDo fjData = new FjDo();
        // 在Service层生成ID
        fjData.setId(IdUtil.fastSimpleUUID()); // 使用hutool生成32位UUID
        fjData.setProvince(dto.getProvince());
        fjData.setCity(dto.getCity());
        fjData.setCounty(dto.getCounty());
        fjData.setTown(dto.getTown());
        fjData.setYear(dto.getYear());
        fjData.setMonth(dto.getMonth());
        fjData.setPrice(dto.getPrice());
        fjData.setChangeRate(dto.getChange());
        return fjData;
    }

    @Override
    public List<GetJgqjzbVo> getJgqjzb(GetJgqjzbDto dto) {
        // 1. 查询各价格区间的房源数量
        List<Map<String, Object>> countList = fjMapper.getJgqjzb(dto);

        // 2. 计算总房源数
        int totalCount = countList.stream()
                .mapToInt(map -> Integer.parseInt(map.get("count_num").toString()))
                .sum();

        // 3. 无数据时直接返回空列表
        if (totalCount == 0) {
            return new ArrayList<>();
        }

        // 4. 计算每个区间的占比（真实比例*100，保留2位小数）
        return countList.stream().map(map -> {
            GetJgqjzbVo vo = new GetJgqjzbVo();
            // 价格区间
            String priceRange = map.get("price_range").toString();
            // 区间数量
            int count = Integer.parseInt(map.get("count_num").toString());
            // 计算占比：(数量/总数)*100，保留2位小数
            double ratio = new BigDecimal(count)
                    .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            vo.setPriceRange(priceRange);
            vo.setRatio(ratio);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Result<TencentDWFWVo> getLocation() {
        try {
            // 构建请求URL
            String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                    .queryParam("key", tencentDWProperties.getKey())
                    .queryParam("output", "json")
                    .build()
                    .toUriString();

            // 获取响应
            String responseBody = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // 阻塞直到拿到结果

            JsonNode rootNode = objectMapper.readTree(responseBody);
            JsonNode resultNode = rootNode.path("result");

            // 提取各节点
            String ipNode = resultNode.get("ip").asText();
            JsonNode adInfoNode = resultNode.path("ad_info");
            JsonNode locationNode = resultNode.path("location");

            // 方式1：先映射ad_info，再补充其他字段
            TencentDWFWVo adInfo = objectMapper.treeToValue(adInfoNode, TencentDWFWVo.class);
            adInfo.setIp(ipNode);
            adInfo.setLat(locationNode.path("lat").asDouble());
            adInfo.setLng(locationNode.path("lng").asDouble());
            return Result.success(TencentDWEnum.IPDW_OK.getMsg(), adInfo);
        }
        catch (Exception e) {
            return Result.error(TencentDWEnum.IPDW_ERROR.getMsg());
        }
    }
}