package com.fjycxt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import com.fjycxt.pojo.Dto.fj.UpdateFjDto;
import com.fjycxt.pojo.Result;
import com.fjycxt.pojo.Vo.fj.getMostHeightFjAreaVo;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FjService {

    /**
     * @description 添加房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param dto
     * @return Result<String>
     */
    Result<String> addFj(AddFjDto dto);

    /**
     * @description 删除房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:53
     * @param  id
     * @return Result<String>
     */
    Result<String> deleteFj(String id);

    /**
     * @description 修改房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:10
     * @param dto
     * @return Result<String>
     */
    Result<String> updateFj(UpdateFjDto dto);

    /**
     * @description 查询房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:27
     * @param dto
     * @return IPage<FjDo>
     */
    IPage<FjDo> getFjPageList(GetFjPageListDto dto);

    /**
     * @description 获取地区下拉
     * @author 黄家力
     * @date 2026/1/5 下午9:04
     * @param  province, city, county
     * @return List<String>
     */
    List<String> getDropdownData(String province, String city, String county);

    /**
     * @description 获取数据详情
     * @author 黄家力
     * @date 2026/3/2 上午9:54
     * @param  id
     * @return FjDo
     */
    FjDo getFjDetail(String id);

    /**
     * @description 获取数据总数（首页）
     * @author 黄家力
     * @date 2026/3/4 下午4:17
     * @return Integer
     */
    Integer getDataTotal();

    /**
     * @description 获取省数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @return
     */
    Integer getProvinceTotal();

    /**
     * @description 获取市数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @param province
     * @return
     */
    Integer getCityTotal(String province);
    /**
     * @description 获取区县数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @param province, city
     * @return
     */
    Integer getCountyTotal(String province, String city);

    /**
     * @description 获取镇数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:40
     * @param province, city, county
     * @return Integer
     */
    Integer getTownTotal(String province, String city, String county);

    /**
     * @description 获取所有省(首页)
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @return
     */
    List<String> getAllProvinces();

    /**
     * @description 获取所有市(首页)
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @param province
     * @return
     */
    List<String> getAllCities(String province);

    /**
     * @description 获取所有县(首页)
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @param province
     * @param city
     * @return List<String>
     */
    List<String> getAllCounties(String province, String city);

    /**
     * @description 获取所有镇(首页)
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @param province
     * @param city
     * @param county
     * @return List<String>
     */
    List<String> getAllTowns(String province, String city, String county);

    /**
     * @description 获取每个月房价排名前20的地区
     * @author 黄家力
     * @date 2026/3/5 上午9:56
     * @param year
     * @param month
     * @return
     */
    List<getMostHeightFjAreaVo> getMostHeightFjArea(String year, String month);

    /**
     * @description 获取所有年份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    List<Integer> getAllYears();

    /**
     * @description 获取所有月份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    List<Integer> getAllMonths();
}
