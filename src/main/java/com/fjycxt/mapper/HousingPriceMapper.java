package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.pojo.Do.HousingPriceDo;
import com.fjycxt.pojo.Dto.housingPrice.AddFjDto;
import com.fjycxt.pojo.Dto.housingPrice.GetFjPageListDto;
import com.fjycxt.pojo.Dto.housingPrice.GetFjdbDto;
import com.fjycxt.pojo.Dto.housingPrice.GetJgqjzbDto;
import com.fjycxt.pojo.Vo.housingPrice.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface HousingPriceMapper extends BaseMapper<HousingPriceDo> {

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param dto
     * @return GetFjxqByIdVo
     */
    GetFjxqByIdVo getFj(AddFjDto dto);

    /**
     * @description 根据房价id查询房价数据详情
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @param id
     * @return GetFjxqByIdVo
     */
    GetFjxqByIdVo getFjxqById(String id);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/10/20 下午8:51
     * @param dto
     * @return GetFjxqByIdVo
     */
    Page<HousingPriceDo> selectPricePageByRegionIds(Page<HousingPriceDo> page, List<String> regionIds, GetFjPageListDto dto);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/10/20 下午8:51
     * @param dto
     * @return GetFjxqByIdVo
     */
    List<HousingPriceDo> selectPricePageByRegionIds(List<String> regionIds, GetFjPageListDto dto);

    /**
     * @description 获取数据总数(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:17
     * @return Integer
     */
    @Select("select count(*) from housing_price")
    Integer getDataTotal();

    /**
     * @description 获取每个月房价排名前20的地区
     * @author 黄家力
     * @date 2026/3/5 上午9:56
     * @param year
     * @param month
     * @return List<GetMostHeightFjAreaVo>
     */
    List<GetMostHeightFjAreaVo> getMostHeightFjArea(String year, String month);

    /**
     * @description 获取每个月涨幅排名前20的地区
     * @author 黄家力
     * @date 2026/3/28 下午7:18
     * @param year
     * @param month
     * @return List<GetMostChangeRateAreaVo>
     */
    List<GetMostChangeRateAreaVo> getMostChangeRateFjArea(String year, String month);

    /**
     * @description 获取每个月涨幅下降排名前20的地区
     * @author 黄家力
     * @date 2026/3/28 下午7:18
     * @param year
     * @param month
     * @return List<GetLowChangeRateAreaVo>
     */
    List<GetLowChangeRateAreaVo> getLowChangeRateFjArea(String year, String month);

    /**
     * @description 获取所有年份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    @Select("select distinct year from housing_price order by year desc")
    List<Integer> getAllYears();

    /**
     * @description 获取所有月份
     * @author 黄家力
     * @date 2026/3/5 上午11:40
     * @return List<Integer>
     */
    @Select("select distinct month from housing_price order by month desc")
    List<Integer> getAllMonths();

    /**
     * @description 获取年份跨度
     * @author 黄家力
     * @date 2026/3/6 上午9:06
     * @return GetYearSpanVo
     */
    GetYearSpanVo getYearSpan();

    /**
     * 批量插入
     * @param list 数据列表
     * @return 插入数量
     */
    void batchSaveCrawlerData(@Param("list") List<HousingPriceDo> list);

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

    /**
     * @description 获取最新年月
     * @author 黄家力
     * @date 2026/9/15 23:21
     * @return GetLatestYearMonthVo
     */
    GetLatestYearMonthVo getLastYearMonth();

    /**
     * @description 获取地区最新年月
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param regionId
     * @return GetLatestYearMonthByRegionIdVo
     */
    GetLatestYearMonthByRegionIdVo getLatestYearMonthByRegionId(String regionId);

    /**
     * @description 获取地区最小年月
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param regionId
     * @return GetLastYearMonthByRegionIdVo
     */
    GetLastYearMonthByRegionIdVo getLastYearMonthByRegionId(String regionId);

    /**
     * @description 获取地区数据总数
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param regionId
     * @return Integer
     */
    Integer getDataTotalByRegionId(String regionId);

    /**
     * @description 获取地区房价数据(回收站)
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param page
     * @param regionIds
     * @param dto
     * @return Page<HousingPriceDo>
     */
    Page<HousingPriceDo> selectRecyclePricePageByRegionIds(Page<HousingPriceDo> page, List<String> regionIds, GetFjPageListDto dto);

    /**
     * @description 获取地区房价数据(回收站)
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param regionIds
     * @param dto
     * @return List<HousingPriceDo>
     */
    List<HousingPriceDo> selectRecyclePricePageByRegionIds(List<String> regionIds, GetFjPageListDto dto);
}