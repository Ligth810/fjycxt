package com.fjycxt.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.mapper.FjMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import com.fjycxt.pojo.Dto.fj.UpdateFjDto;
import com.fjycxt.pojo.Result;
import com.fjycxt.pojo.Vo.fj.getMostHeightFjAreaVo;
import com.fjycxt.service.FjService;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional
public class FjServiceImpl implements FjService{

    @Resource
    private LogUtils logUtils;

    @Resource
    private FjMapper fjMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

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
        return Result.successMsg("添加成功");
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
        fjMapper.deleteById(id);
        return Result.successMsg("删除成功");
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
        return Result.successMsg("修改成功");
    }

    @Override
    public IPage<FjDo> getFjPageList(GetFjPageListDto dto) {
        IPage<FjDo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return fjMapper.getFjPageList(page, dto);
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
    public FjDo getFjDetail(String id) {
        FjDo fj = fjMapper.selectById(id);
        return fj;
    }

    @Override
    public Integer getDataTotal() {
        return fjMapper.getDataTotal();
    }

    @Override
    public Integer getProvinceTotal() {
        return fjMapper.getProvinceTotal();
    }

    @Override
    public Integer getCityTotal(String province) {
        return fjMapper.getCityTotal(province);
    }

    @Override
    public Integer getCountyTotal(String province, String city) {
        return fjMapper.getCountyTotal(province, city);
    }

    @Override
    public Integer getTownTotal(String province, String city, String county) {
        return fjMapper.getTownTotal(province, city, county);
    }

    @Override
    public List<String> getAllProvinces() {
        return fjMapper.getAllProvinces();
    }

    @Override
    public List<String> getAllCities(String province) {
        return fjMapper.getAllCities(province);
    }

    @Override
    public List<String> getAllCounties(String province, String city) {
        return fjMapper.getAllCounties(province, city);
    }

    @Override
    public List<String> getAllTowns(String province, String city, String county) {
        return fjMapper.getAllTowns(province, city, county);
    }

    @Override
    public List<getMostHeightFjAreaVo> getMostHeightFjArea(String year, String month) {
        // 1. 调用Mapper查询数据
        List<getMostHeightFjAreaVo> list = fjMapper.getMostHeightFjArea(year, month);

        // 2. 如果查询结果为空，返回空列表
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }

        // 3. 遍历处理每条数据，将"全部"替换为空字符串
        for (getMostHeightFjAreaVo vo : list) {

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
    public List<Integer> getAllYears() {
        return fjMapper.getAllYears();
    }

    @Override
    public List<Integer> getAllMonths() {
        return fjMapper.getAllMonths();
    }
}