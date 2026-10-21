package com.fjycxt.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fjycxt.common.enums.LogRateEnum;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.tencentDW.TencentDWEnum;
import com.fjycxt.common.tencentDW.TencentDWProperties;
import com.fjycxt.common.utils.DateUtils;
import com.fjycxt.mapper.BaseRegionMapper;
import com.fjycxt.mapper.HousingPriceMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.BaseRegionDo;
import com.fjycxt.pojo.Do.HousingPriceDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.housingPrice.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.housingPrice.GetFjxqByIdVo;
import com.fjycxt.pojo.Vo.housingPrice.GetJgqjzbVo;
import com.fjycxt.pojo.Vo.housingPrice.GetMostHeightFjAreaVo;
import com.fjycxt.pojo.Vo.housingPrice.TencentDWFWVo;
import com.fjycxt.service.HousingPriceService;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class HousingPriceServiceImpl implements HousingPriceService {

    @Resource
    private LogUtils logUtils;

    @Resource
    private HousingPriceMapper housingPriceMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private TencentDWProperties tencentDWProperties;

    @Resource
    private WebClient webClient;

    @Resource
    private BaseRegionMapper baseRegionMapper;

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
        GetFjxqByIdVo fjOne = housingPriceMapper.getFj(dto);
        BaseRegionDo baseRegionDo = baseRegionMapper.selectOne(new LambdaQueryWrapper<BaseRegionDo>()
                .eq(BaseRegionDo::getProvince, dto.getProvince())
                .eq(BaseRegionDo::getCity, dto.getCity())
                .eq(BaseRegionDo::getCounty, dto.getCounty())
                .eq(BaseRegionDo::getTown, dto.getTown()));
        if (fjOne != null) {
            return Result.error("该地区本月份已有数据");
        }
        String uuid = UUID.randomUUID().toString();
        HousingPriceDo fj=new HousingPriceDo();
        fj.setId(uuid);
        fj.setRegionId(baseRegionDo.getId());
        BeanUtils.copyProperties(dto, fj);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+username  + "添加"+"["+dto.getProvince()+"-"+dto.getCity()+"-"+dto.getCounty()+"-"+dto.getTown()+"-"+dto.getYear()+"年"+dto.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(id,username,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        housingPriceMapper.insert(fj);
        return Result.success("添加成功");
    }

    @Override
    public Result<String> deleteFj(String id) {
        GetFjxqByIdVo fj = housingPriceMapper.getFjxqById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+"删除"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        HousingPriceDo fjdo = new HousingPriceDo();
        BeanUtils.copyProperties(fj, fjdo);
        fjdo.setDeleted(1L);
        housingPriceMapper.updateById(fjdo);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> cdDeleteFj(String id) {
        GetFjxqByIdVo fj = housingPriceMapper.getFjxqById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+"彻底删除"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        housingPriceMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> recoverFj(String id) {
        GetFjxqByIdVo fj = housingPriceMapper.getFjxqById(id);
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId= (String) claims.get("id");
        String adminUsername= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+"恢复房价"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        HousingPriceDo fjdo = new HousingPriceDo();
        BeanUtils.copyProperties(fj, fjdo);
        fjdo.setDeleted(0L);
        housingPriceMapper.updateById(fjdo);
        return Result.success("恢复成功");
    }

    @Override
    public Result<String> deleteFjByIds(List<String> ids) {
        // 当前登录管理员 + 权限校验
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId = (String) claims.get("id");
        String adminUsername = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        // 批量逻辑删除（deleted = 1）
        housingPriceMapper.update(new LambdaUpdateWrapper<HousingPriceDo>().in(HousingPriceDo::getId, ids).set(HousingPriceDo::getDeleted, 1L));
        // 记录日志
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + "删除" + "[" + ids + "]" + "房价";
        logUtils.insertLog(adminId, adminUsername, logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("删除成功，共删除 " + ids.size() + " 条房价数据");
    }

    @Override
    public Result<String> cdDeleteFjByIds(List<String> ids) {
        // 当前登录管理员 + 权限校验
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId = (String) claims.get("id");
        String adminUsername = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        // 批量物理删除
        housingPriceMapper.deleteBatchIds(ids);
        // 记录日志
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + "彻底删除" + "[" + ids + "]" + "房价";
        logUtils.insertLog(adminId, adminUsername, logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("删除成功，共彻底删除 " + ids.size() + " 条房价数据");
    }

    @Override
    public Result<String> recoverFjByIds(List<String> ids) {
        // 当前登录管理员 + 权限校验
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId = (String) claims.get("id");
        String adminUsername = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(Long.valueOf(typeDm));
        if (typeDm < 3) {
            return Result.error("您的权限不足，无法删除");
        }
        // 批量恢复（deleted = 0）
        housingPriceMapper.update(new LambdaUpdateWrapper<HousingPriceDo>().in(HousingPriceDo::getId, ids).set(HousingPriceDo::getDeleted, 0L));
        // 记录日志
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + "恢复房价" + "[" + ids + "]" + "房价";
        logUtils.insertLog(adminId, adminUsername, logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("恢复成功，共恢复 " + ids.size() + " 条房价数据");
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
        GetFjxqByIdVo fj = housingPriceMapper.getFjxqById(dto.getId());
        fj.setPrice(dto.getPrice());
        fj.setChangeRate(dto.getChangeRate());
        HousingPriceDo fjdo = new HousingPriceDo();
        BeanUtils.copyProperties(fj, fjdo);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+"修改"+ "["+fj.getProvince()+"-"+fj.getCity()+"-"+fj.getCounty()+"-"+fj.getTown()+"-"+fj.getYear()+"年"+fj.getMonth()+"月"+"]"+"房价";
        logUtils.insertLog(adminId,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate());
        housingPriceMapper.updateById(fjdo);
        return Result.success("修改成功");
    }

//    @Override
//    public Page<GetFjxqByIdVo> getFjPageList(PageParam pageParam, GetFjPageListDto dto) {
//        if(pageParam == null){
//            List<GetFjxqByIdVo> list=fjMapper.getFjPageList(dto);
//            Page<GetFjxqByIdVo> page = new Page<>();
//            page.setRecords(list);
//            return page;
//        }
//        return fjMapper.getFjPageList(pageParam.build(), dto);
//    }

    @Override
    public Page<GetFjxqByIdVo> getFjPageList(PageDto pageDto, GetFjPageListDto dto) {
        LambdaQueryWrapper<BaseRegionDo> regionWrapper = new LambdaQueryWrapper<>();
        regionWrapper.eq(BaseRegionDo::getDeleted, 0L)
                .eq(dto.getProvince() != null && !dto.getProvince().isEmpty(), BaseRegionDo::getProvince, dto.getProvince())
                .eq(dto.getCity() != null && !dto.getCity().isEmpty(), BaseRegionDo::getCity, dto.getCity())
                .eq(dto.getCounty() != null && !dto.getCounty().isEmpty(), BaseRegionDo::getCounty, dto.getCounty())
                .eq(dto.getTown() != null && !dto.getTown().isEmpty(), BaseRegionDo::getTown, dto.getTown());
        List<BaseRegionDo> regions = baseRegionMapper.selectList(regionWrapper);

        if (regions == null || regions.isEmpty()) {
            return new Page<>();
        }

        Map<String, BaseRegionDo> regionMap = regions.stream()
                .collect(Collectors.toMap(BaseRegionDo::getId, r -> r));
        List<String> regionIds = new ArrayList<>(regionMap.keySet());

        LambdaQueryWrapper<HousingPriceDo> priceWrapper = new LambdaQueryWrapper<>();
        priceWrapper.eq(HousingPriceDo::getDeleted, 0L)
                .in(HousingPriceDo::getRegionId, regionIds);

        if (dto.getStartTime() != null && !dto.getStartTime().isEmpty()) {
            int startVal = Integer.parseInt(dto.getStartTime().substring(0, 4)) * 100
                    + Integer.parseInt(dto.getStartTime().substring(5, 7));
            priceWrapper.apply("year * 100 + month >= {0}", startVal);
        }
        if (dto.getEndTime() != null && !dto.getEndTime().isEmpty()) {
            int endVal = Integer.parseInt(dto.getEndTime().substring(0, 4)) * 100
                    + Integer.parseInt(dto.getEndTime().substring(5, 7));
            priceWrapper.apply("year * 100 + month <= {0}", endVal);
        }

        Page<HousingPriceDo> pricePage;
        if (pageDto == null) {
            List<HousingPriceDo> allList = housingPriceMapper.selectList(priceWrapper);
            pricePage = new Page<>(1, allList.size());
            pricePage.setRecords(allList);
        } else {
            pricePage = housingPriceMapper.selectPage(
                    new Page<>(pageDto.getPageNum(), pageDto.getPageSize()), priceWrapper);
        }

        Page<GetFjxqByIdVo> result = new Page<>(pricePage.getCurrent(), pricePage.getSize(), pricePage.getTotal());
        result.setRecords(pricePage.getRecords().stream().map(hp -> {
            GetFjxqByIdVo vo = new GetFjxqByIdVo();
            BeanUtils.copyProperties(hp, vo);
            BaseRegionDo r = regionMap.get(hp.getRegionId());
            if (r != null) {
                vo.setProvince(r.getProvince());
                vo.setCity(r.getCity());
                vo.setCounty(r.getCounty());
                vo.setTown(r.getTown());
            }
            return vo;
        }).collect(Collectors.toList()));
        return result;
    }

    @Override
    public Page<GetFjxqByIdVo> getFjRecyclePageList(PageDto pageDto, GetFjPageListDto dto) {
        List<BaseRegionDo> regions = baseRegionMapper.getRegionListByCondition(dto);

        if (regions == null || regions.isEmpty()) {
            return new Page<>();
        }

        Map<String, BaseRegionDo> regionMap = regions.stream()
                .collect(Collectors.toMap(BaseRegionDo::getId, r -> r));
        List<String> regionIds = new ArrayList<>(regionMap.keySet());

        Page<HousingPriceDo> pricePage;
        if (pageDto == null) {
            List<HousingPriceDo> allList = housingPriceMapper.selectRecyclePricePageByRegionIds(regionIds, dto);
            pricePage = new Page<>(1, allList.size());
            pricePage.setRecords(allList);
        } else {
            pricePage = housingPriceMapper.selectRecyclePricePageByRegionIds(
                    new Page<>(pageDto.getPageNum(), pageDto.getPageSize()), regionIds, dto);
        }

        Page<GetFjxqByIdVo> result = new Page<>(pricePage.getCurrent(), pricePage.getSize(), pricePage.getTotal());
        result.setRecords(pricePage.getRecords().stream().map(hp -> {
            GetFjxqByIdVo vo = new GetFjxqByIdVo();
            BeanUtils.copyProperties(hp, vo);
            BaseRegionDo r = regionMap.get(hp.getRegionId());
            if (r != null) {
                vo.setProvince(r.getProvince());
                vo.setCity(r.getCity());
                vo.setCounty(r.getCounty());
                vo.setTown(r.getTown());
            }
            return vo;
        }).collect(Collectors.toList()));
        return result;
    }

    @Override
    public List<GetMostHeightFjAreaVo> getMostHeightFjArea(String year, String month) {
        // 1. 调用Mapper查询数据
        List<GetMostHeightFjAreaVo> list = housingPriceMapper.getMostHeightFjArea(year, month);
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
        List<HousingPriceDo> fjDataList = dto.stream()
                .map(this::convertToFjData)
                .collect(Collectors.toList());
        housingPriceMapper.batchSaveCrawlerData(fjDataList);
        return Result.success("批量保存成功");
    }

    private HousingPriceDo convertToFjData(CrawlerDataDto dto) {
        HousingPriceDo fjData = new HousingPriceDo();
        BaseRegionDo baseRegionDo = baseRegionMapper.selectOne(new LambdaQueryWrapper<BaseRegionDo>()
                .eq(BaseRegionDo::getProvince, dto.getProvince())
                .eq(BaseRegionDo::getCity, dto.getCity())
                .eq(BaseRegionDo::getCounty, dto.getCounty())
                .eq(BaseRegionDo::getTown, dto.getTown()));
        // 在Service层生成ID
        fjData.setId(IdUtil.fastSimpleUUID()); // 使用hutool生成32位UUID
        fjData.setRegionId(baseRegionDo.getId());
        fjData.setYear(dto.getYear());
        fjData.setMonth(dto.getMonth());
        fjData.setPrice(dto.getPrice());
        fjData.setChangeRate(dto.getChange());
        return fjData;
    }

    @Override
    public List<GetJgqjzbVo> getJgqjzb(GetJgqjzbDto dto) {
        // 1. 查询各价格区间的房源数量
        List<Map<String, Object>> countList = housingPriceMapper.getJgqjzb(dto);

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