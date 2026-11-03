package com.fjycxt.basedata.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.basedata.mapper.BaseRegionMapper;
import com.fjycxt.basedata.mapper.HousingPriceMapper;
import com.fjycxt.basedata.pojo.Do.BaseRegionDo;
import com.fjycxt.basedata.pojo.Do.HousingPriceDo;
import com.fjycxt.common.domain.Result;
import com.fjycxt.common.enums.LogRateEnum;
import com.fjycxt.common.enums.RedisEnum;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.utils.BeanCopyUtils;
import com.fjycxt.common.utils.DateUtils;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import com.fjycxt.basedata.pojo.Dto.baseRegion.AddRegionDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.GetRegionInfoDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.GetRegionPageDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.UpdateRegionByIdDto;
import com.fjycxt.basedata.pojo.Vo.baseRegion.GetRegionInfoVo;
import com.fjycxt.basedata.pojo.Vo.baseRegion.GetRegionPageVo;
import com.fjycxt.basedata.pojo.Vo.baseRegion.RegionTreeVo;
import com.fjycxt.basedata.pojo.Vo.housingPrice.GetLastYearMonthByRegionIdVo;
import com.fjycxt.basedata.pojo.Vo.housingPrice.GetLatestYearMonthByRegionIdVo;
import com.fjycxt.basedata.service.BaseRegionService;
import com.fjycxt.user.mapper.UserMapper;
import com.fjycxt.user.pojo.Do.UserDo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class BaseRegionServiceImpl implements BaseRegionService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private LogUtils logUtils;

    @Resource
    private BaseRegionMapper baseRegionMapper;

    @Resource
    private HousingPriceMapper housingPriceMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public List<String> getDropdownData(String province, String city, String county) {
        if (StringUtils.isBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getProvinces();
        } else if (StringUtils.isNotBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getCities(province);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getCounties(province, city);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isNotBlank(county)) {
            return baseRegionMapper.getTowns(province, city, county);
        } else {
            throw new IllegalArgumentException("请按照省、市、县的顺序选择");
        }
    }

    @Override
    public List<String> getRecycleDropdownData(String province, String city, String county) {
        if (StringUtils.isBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getProvincesTotal();
        } else if (StringUtils.isNotBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getCitiesTotal(province);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isBlank(county)) {
            return baseRegionMapper.getCountiesTotal(province, city);
        } else if (StringUtils.isNotBlank(province) && StringUtils.isNotBlank(city) && StringUtils.isNotBlank(county)) {
            return baseRegionMapper.getTownsTotal(province, city, county);
        } else {
            throw new IllegalArgumentException("请按照省、市、县的顺序选择");
        }
    }

    @Override
    public Page<GetRegionPageVo> getRegionPageList(PageDto pageDto, GetRegionPageDto dto) {
        if(pageDto == null){
            List<GetRegionPageVo> list= baseRegionMapper.getRegionPageList(dto);
            Page<GetRegionPageVo> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return baseRegionMapper.getRegionPageList(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()), dto);
    }

    @Override
    public Result<String> addRegion(AddRegionDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        BaseRegionDo region = baseRegionMapper.selectOne(new LambdaQueryWrapper<BaseRegionDo>()
                .eq(BaseRegionDo::getProvince, dto.getProvince())
                .eq(BaseRegionDo::getCity, dto.getCity())
                .eq(BaseRegionDo::getCounty, dto.getCounty())
                .eq(BaseRegionDo::getTown, dto.getTown()));
        if(region != null){
            return Result.error("区域已存在");
        }
        BaseRegionDo baseRegionDo = new BaseRegionDo();
        BeanCopyUtils.copy(dto, baseRegionDo);
        baseRegionMapper.insert(baseRegionDo);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+ "超级管理员"+ admin.getUsername() + "添加了区域" + baseRegionDo.getProvince() + baseRegionDo.getCity() + baseRegionDo.getCounty() + baseRegionDo.getTown();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        return Result.success("添加成功");
    }

    @Override
    public Result<String> updateRegionById(UpdateRegionByIdDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        BaseRegionDo baseRegionDo = baseRegionMapper.selectById(dto.getId());
        baseRegionDo.setUrl(dto.getUrl());
        baseRegionMapper.updateById(baseRegionDo);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+ "超级管理员"+ admin.getUsername() + "修改了区域" + baseRegionDo.getProvince() + baseRegionDo.getCity() + baseRegionDo.getCounty() + baseRegionDo.getTown();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        return Result.success("修改成功");
    }

    @Override
    public Result<String> deleteRegionById(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        BaseRegionDo baseRegionDo = baseRegionMapper.selectById(id);
        baseRegionDo.setDeleted(1L);
        List<HousingPriceDo> housingPriceDoList = housingPriceMapper.selectList(new LambdaQueryWrapper<HousingPriceDo>().eq(HousingPriceDo::getRegionId, id));
        housingPriceDoList.forEach(housingPriceDo -> {
            housingPriceDo.setDeleted(1L);
            housingPriceMapper.updateById(housingPriceDo);
        });
        baseRegionMapper.updateById(baseRegionDo);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+ "超级管理员"+ admin.getUsername() + "删除了区域" + baseRegionDo.getProvince() + baseRegionDo.getCity() + baseRegionDo.getCounty() + baseRegionDo.getTown();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        return Result.success("删除成功");
    }

    @Override
    public Result<String> recoverRegionById(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        BaseRegionDo baseRegionDo = baseRegionMapper.selectById(id);
        baseRegionDo.setDeleted(0L);
        List<HousingPriceDo> housingPriceDoList = housingPriceMapper.selectList(new LambdaQueryWrapper<HousingPriceDo>().eq(HousingPriceDo::getRegionId, id));
        housingPriceDoList.forEach(housingPriceDo -> {
            housingPriceDo.setDeleted(0L);
            housingPriceMapper.updateById(housingPriceDo);
        });
        baseRegionMapper.updateById(baseRegionDo);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+ "超级管理员"+ admin.getUsername() + "恢复了区域" + baseRegionDo.getProvince() + baseRegionDo.getCity() + baseRegionDo.getCounty() + baseRegionDo.getTown();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        return Result.success("恢复成功");
    }

    @Override
    public Result<String> cddeleteRegionById(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        BaseRegionDo baseRegionDo = baseRegionMapper.selectById(id);
        baseRegionMapper.deleteById(baseRegionDo);
        housingPriceMapper.delete(new LambdaQueryWrapper<HousingPriceDo>().eq(HousingPriceDo::getRegionId, id));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+ "超级管理员"+ admin.getUsername() + "彻底删除了区域" + baseRegionDo.getProvince() + baseRegionDo.getCity() + baseRegionDo.getCounty() + baseRegionDo.getTown();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        return Result.success("永久删除成功");
    }

    @Override
    public Result<String> deleteRegionByIds(List<String> ids) {
        // 当前登录管理员
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId = (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        // 批量查询区域
        List<BaseRegionDo> regionList = baseRegionMapper.selectBatchIds(ids);
        // 批量逻辑删除区域（deleted = 1）
        baseRegionMapper.update(new LambdaUpdateWrapper<BaseRegionDo>().in(BaseRegionDo::getId, ids).set(BaseRegionDo::getDeleted, 1L));
        // 批量逻辑删除关联房价数据（deleted = 1）
        housingPriceMapper.update(new LambdaUpdateWrapper<HousingPriceDo>().in(HousingPriceDo::getRegionId, ids).set(HousingPriceDo::getDeleted, 1L));
        // 记录日志
        String regionNames = regionList.stream()
                .map(r -> r.getProvince() + r.getCity() + r.getCounty() + r.getTown())
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + "超级管理员" + admin.getUsername() + "删除了区域" + regionNames;
        logUtils.insertLog(AdminId, admin.getUsername(), logStr, admin.getUserTypeDm(), admin.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        // 清空 Redis 缓存
        stringRedisTemplate.delete(RedisEnum.REGION_TREE_ALL.getKey());
        return Result.success("删除成功，共删除 " + regionList.size() + " 个区域");
    }

    @Override
    public Result<String> recoverRegionByIds(List<String> ids) {
        // 当前登录管理员
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId = (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        // 批量查询区域
        List<BaseRegionDo> regionList = baseRegionMapper.selectBatchIds(ids);
        // 批量恢复区域（deleted = 0）
        baseRegionMapper.update(new LambdaUpdateWrapper<BaseRegionDo>().in(BaseRegionDo::getId, ids).set(BaseRegionDo::getDeleted, 0L));
        // 批量恢复关联房价数据（deleted = 0）
        housingPriceMapper.update(new LambdaUpdateWrapper<HousingPriceDo>().in(HousingPriceDo::getRegionId, ids).set(HousingPriceDo::getDeleted, 0L));
        // 记录日志
        String regionNames = regionList.stream()
                .map(r -> r.getProvince() + r.getCity() + r.getCounty() + r.getTown())
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + "超级管理员" + admin.getUsername() + "恢复了区域" + regionNames;
        logUtils.insertLog(AdminId, admin.getUsername(), logStr, admin.getUserTypeDm(), admin.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        // 清空 Redis 缓存
        stringRedisTemplate.delete(RedisEnum.REGION_TREE_ALL.getKey());
        return Result.success("恢复成功，共恢复 " + regionList.size() + " 个区域");
    }

    @Override
    public Result<String> cddeleteRegionByIds(List<String> ids) {
        // 当前登录管理员
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId = (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        // 批量查询区域
        List<BaseRegionDo> regionList = baseRegionMapper.selectBatchIds(ids);
        // 批量物理删除区域
        baseRegionMapper.deleteBatchIds(ids);
        // 批量物理删除关联房价数据
        housingPriceMapper.delete(new LambdaQueryWrapper<HousingPriceDo>().in(HousingPriceDo::getRegionId, ids));
        // 记录日志
        String regionNames = regionList.stream()
                .map(r -> r.getProvince() + r.getCity() + r.getCounty() + r.getTown())
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + "超级管理员" + admin.getUsername() + "彻底删除了区域" + regionNames;
        logUtils.insertLog(AdminId, admin.getUsername(), logStr, admin.getUserTypeDm(), admin.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("永久删除成功，共彻底删除 " + regionList.size() + " 个区域");
    }

    @Override
    public Result<List<RegionTreeVo>> buildRegionTree() {
        // 1. 先查 Redis
        String json = stringRedisTemplate.opsForValue().get(RedisEnum.REGION_TREE_ALL.getKey());
        if (StringUtils.isNotBlank(json)) {
            List<RegionTreeVo> cacheList = JSON.parseArray(json, RegionTreeVo.class);
            return Result.success(cacheList);
        }
        // 2. 查全部区域
        List<BaseRegionDo> list = baseRegionMapper.selectList(new LambdaQueryWrapper<BaseRegionDo>()
                .orderByAsc(BaseRegionDo::getProvince)
                .orderByAsc(BaseRegionDo::getCity)
                .orderByAsc(BaseRegionDo::getCounty)
                .orderByAsc(BaseRegionDo::getTown)
        );
        if (list.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        // 3. 组装树
        // 省 -> 省节点
        Map<String, RegionTreeVo> provinceMap = new LinkedHashMap<>();
        // 省 -> (市 -> 市节点)
        Map<String, Map<String, RegionTreeVo>> cityMap = new HashMap<>();
        // 省-市 -> (区 -> 区节点)
        Map<String, Map<String, RegionTreeVo>> countyMap = new HashMap<>();
        // 省-市-区 -> (镇 -> 镇节点)
        Map<String, Map<String, RegionTreeVo>> townMap = new HashMap<>();
        for (BaseRegionDo region : list) {
            // 省
            RegionTreeVo provinceNode = provinceMap.computeIfAbsent(region.getProvince(), RegionTreeVo::new);
            // 市：若新建，直接挂到省下
            Map<String, RegionTreeVo> cities = cityMap.computeIfAbsent(region.getProvince(), k -> new LinkedHashMap<>());
            RegionTreeVo cityNode = cities.computeIfAbsent(region.getCity(), name -> {
                RegionTreeVo node = new RegionTreeVo(name);
                provinceNode.getChildren().add(node);
                return node;
            });
            // 区：若新建，直接挂到市下
            String cityKey = region.getProvince() + "\u0000" + region.getCity();
            Map<String, RegionTreeVo> counties = countyMap.computeIfAbsent(cityKey, k -> new LinkedHashMap<>());
            RegionTreeVo countyNode = counties.computeIfAbsent(region.getCounty(), name -> {
                RegionTreeVo node = new RegionTreeVo(name);
                cityNode.getChildren().add(node);
                return node;
            });
            // 镇：若新建，直接挂到区下
            String countyKey = cityKey + "\u0000" + region.getCounty();
            Map<String, RegionTreeVo> towns = townMap.computeIfAbsent(countyKey, k -> new LinkedHashMap<>());
            towns.computeIfAbsent(region.getTown(), name -> {
                RegionTreeVo node = new RegionTreeVo(name);
                countyNode.getChildren().add(node);
                return node;
            });
        }
        List<RegionTreeVo> result = new ArrayList<>(provinceMap.values());
        // 4. 写入 Redis，设置过期时间，比如 24 小时
        stringRedisTemplate.opsForValue().set(RedisEnum.REGION_TREE_ALL.getKey(), JSON.toJSONString(result), Duration.ofHours(24));
        return Result.success(result);
    }

    @Override
    public Result<GetRegionInfoVo> getRegionInfo(GetRegionInfoDto dto) {
        BaseRegionDo region = baseRegionMapper.selectOne(new LambdaQueryWrapper<BaseRegionDo>()
                .eq(BaseRegionDo::getProvince, dto.getProvince())
                .eq(BaseRegionDo::getCity, dto.getCity())
                .eq(BaseRegionDo::getCounty, dto.getCounty())
                .eq(BaseRegionDo::getTown, dto.getTown()));
        if (region == null) {
            return Result.error("区域不存在");
        }
        Long id = region.getId();
        GetLatestYearMonthByRegionIdVo latestYearMonth = housingPriceMapper.getLatestYearMonthByRegionId(id);
        GetLastYearMonthByRegionIdVo lastYearMonth = housingPriceMapper.getLastYearMonthByRegionId(id);
        Integer count = housingPriceMapper.getDataTotalByRegionId(id);
        GetRegionInfoVo vo = new GetRegionInfoVo();
        vo.setMaxYear(latestYearMonth.getYear());
        vo.setMinYear(lastYearMonth.getYear());
        vo.setMaxMonth(latestYearMonth.getMonth());
        vo.setMinMonth(lastYearMonth.getMonth());
        vo.setDataCount(count);
        return Result.success(vo);
    }
}
