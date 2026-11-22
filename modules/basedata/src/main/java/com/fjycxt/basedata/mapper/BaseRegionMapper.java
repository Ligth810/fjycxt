package com.fjycxt.basedata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.basedata.pojo.entity.BaseRegionDo;
import com.fjycxt.basedata.pojo.dto.baseRegion.GetRecycleRegionPageDto;
import com.fjycxt.basedata.pojo.dto.housingPrice.GetFjPageListDto;
import com.fjycxt.basedata.pojo.dto.baseRegion.GetRegionPageDto;
import com.fjycxt.basedata.pojo.dto.baseRegion.GetUrlDto;
import com.fjycxt.basedata.pojo.vo.baseRegion.GetRecycleRegionPageVo;
import com.fjycxt.basedata.pojo.vo.baseRegion.GetRegionPageVo;
import com.fjycxt.basedata.pojo.vo.baseRegion.GetUrlVo;
import com.fjycxt.basedata.pojo.vo.baseRegion.MostPopularAreaVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface BaseRegionMapper extends BaseMapper<BaseRegionDo> {

    /**
     * @description 获取url
     * @author 黄家力
     * @date 2026/4/2 下午3:39
     * @param dto 获取url参数dto
     * @return String
     */
    GetUrlVo getUrl(GetUrlDto dto);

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
     * @description 获取省
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @return List<String>
     */
    List<String> getProvincesTotal();

    /**
     * @description 获取市
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @return List<String>
     */
    List<String> getCitiesTotal(String province);

    /**
     * @description 获取县
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @param city
     * @return List<String>
     */
    List<String> getCountiesTotal(String province, String city);

    /**
     * @description 获取镇
     * @author 黄家力
     * @date 2026/1/5 下午9:05
     * @param province
     * @param city
     * @param county
     * @return List<String>
     */
    List<String> getTownsTotal(String province, String city, String county);

    /**
     * @description 获取省数量(首页)
     * @author 黄家力
     * @date 2026/3/4 下午4:23
     * @return
     */
    @Select("select count(distinct province) from base_region")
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
    @Select("select distinct province from base_region")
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
     * @description 查询区域分页列表
     * @author 黄家力
     * @date 2026/9/12 15:14
      * @param dto
     * @return Page<GetRegionPageVo>
     */
    Page<GetRegionPageVo> getRegionPageList(Page<GetRegionPageVo> page, GetRegionPageDto dto);

    /**
     * @description 查询区域列表
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return List<GetRegionPageVo>
     */
    List<GetRegionPageVo> getRegionPageList(@Param("dto") GetRegionPageDto dto);

    /**
     * @description 查询回收站区域分页列表
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return Page<GetRegionPageVo>
     */
    Page<GetRecycleRegionPageVo> getRecycleRegionPageList(Page<GetRecycleRegionPageVo> page, GetRecycleRegionPageDto dto);

    /**
     * @description 查询回收站区域分页列表
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return List<GetRegionPageVo>
     */
    List<BaseRegionDo> getRecycleRegionList(GetFjPageListDto dto);

    /**
     * @description 查询区域列表
     * @author 黄家力
     * @date 2026/10/21 13:53
     * @param dto
     * @return List<BaseRegionDo>
     */
    List<BaseRegionDo> getRegionListByCondition(@Param("dto") GetFjPageListDto dto);
}