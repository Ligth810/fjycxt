package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import com.fjycxt.pojo.Dto.fj.GetFjdbDto;
import com.fjycxt.pojo.Dto.fj.GetJgqjzbDto;
import com.fjycxt.pojo.Vo.fj.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface FjMapper extends BaseMapper<FjDo> {

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param dto
     * @return FjDo
     */
    @Select("select * from fj where province=#{province} and city=#{city} and county=#{county} and town=#{town} and year=#{year} and month=#{month}")
    FjDo getFj(AddFjDto dto);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param dto
     * @return FjDo
     */
    Page<FjDo> getFjPageList(Page<FjDo> page, GetFjPageListDto dto);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/3/27 下午8:51
     * @param dto
     * @return FjDo
     */
    List<FjDo> getFjPageList(@Param("dto") GetFjPageListDto dto);

    /**
     * @description 获取回收站数据
     * @author 黄家力
     * @date 2026/3/27 下午8:51
     * @param dto
     * @return FjDo
     */
    Page<FjDo> getFjRecyclePageList(Page<FjDo> page, GetFjPageListDto dto);

    /**
     * @description 获取省
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @return List<String>
     */
    List<String> getProvinces();

    /**
     * @description 获取市
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @return List<String>
     */
    List<String> getCities(String province);

    /**
     * @description 获取县
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @param city
     * @return List<String>
     */
    List<String> getCounties(String province, String city);

    /**
     * @description 获取镇
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @param city
     * @param county
     * @return List<String>
     */
    List<String> getTowns(String province, String city, String county);

    /**
     * @description 获取数据总数(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:17
     * @return Integer
     */
    @Select("select count(*) from fj")
    Integer getDataTotal();

    /**
     * @description 获取省数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @return
     */
    @Select("select count(distinct province) from fj")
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
     * @description 获取县数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @param province
     * @param city
     * @return
     */
    Integer getCountyTotal(String province, String city);

    /**
     * @description 获取镇数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @param province
     * @param city
     * @param county
     * @return
     */
    Integer getTownTotal(String province, String city, String county);

    /**
     * @description 获取所有省(首页）
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @return
     */
    @Select("select distinct province from fj")
    List<String> getAllProvinces();

    /**
     * @description 获取所有市(首页）
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @param province
     * @return
     */
    List<String> getAllCities(String province);

    /**
     * @description 获取所有县(首页）
     * @author 黄家力
     * @date 2026/3/4 下午6:13
     * @param province
     * @param city
     * @return List<String>
     */
    List<String> getAllCounties(String province, String city);

    /**
     * @description 获取所有镇(首页）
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
    List<GetMostHeightFjAreaVo> getMostHeightFjArea(String year, String month);

    /**
     * @description 获取每个月涨幅排名前20的地区
     * @author 黄家力
     * @date 2026/3/28 下午7:18
     * @param year
     * @param month
     * @return List<getMostChangeRateAreaVo>
     */
    List<GetMostChangeRateAreaVo> getMostChangeRateFjArea(String year, String month);

    /**
     * @description 获取每个月涨幅下降排名前20的地区
     * @author 黄家力
     * @date 2026/3/28 下午7:18
     * @param year
     * @param month
     * @return List<getLowChangeRateAreaVo>
     */
    List<GetLowChangeRateAreaVo> getLowChangeRateFjArea(String year, String month);

    /**
     * @description 获取所有年份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    @Select("select distinct year from fj order by year desc")
    List<Integer> getAllYears();

    /**
     * @description 获取所有月份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    @Select("select distinct month from fj order by month desc")
    List<Integer> getAllMonths();

    /**
     * @description 获取年份跨度
     * @author 黄家力
     * @date 2026/3/6 上午9:06
     * @return getYearSpanVo
     */
    GetYearSpanVo getYearSpan();

    /**
     * 批量插入
     * @param list 数据列表
     * @return 插入数量
     */
    void batchSaveCrawlerData(@Param("list") List<FjDo> list);

    /**
     * @description 获取价格区间占比
     * @author 黄家力
     * @date 2026/3/26 下午8:07
     * @param dto
     * @return List<GetJgqjzbVo>
     */
    @MapKey("priceRange")
    List<Map<String, Object>> getJgqjzb(GetJgqjzbDto dto);

    /**
     * @description 获取某一月房价Vo
     * @author 黄家力
     * @date 2026/3/29 下午2:01
     * @param dto
     * @return List<GetFjdbVo>
     */
    GetFjdbVo getFjdb(GetFjdbDto dto);
}
