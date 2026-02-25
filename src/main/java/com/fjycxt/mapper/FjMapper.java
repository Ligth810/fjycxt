package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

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
    IPage<FjDo> getFjPageList(IPage<FjDo> page,GetFjPageListDto dto);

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
}
