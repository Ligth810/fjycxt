package com.fjycxt.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fjycxt.mapper.BaseRegionMapper;
import com.fjycxt.service.BaseRegionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BaseRegionServiceImpl implements BaseRegionService {

    @Resource
    private BaseRegionMapper baseRegionMapper;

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
}
