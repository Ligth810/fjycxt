package com.fjycxt.basedata.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.AddRegionDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.GetRegionInfoDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.GetRegionPageDto;
import com.fjycxt.basedata.pojo.Dto.baseRegion.UpdateRegionByIdDto;
import com.fjycxt.basedata.pojo.Vo.baseRegion.GetRegionInfoVo;
import com.fjycxt.basedata.pojo.Vo.baseRegion.GetRegionPageVo;
import com.fjycxt.basedata.pojo.Vo.baseRegion.RegionTreeVo;
import java.util.List;

public interface BaseRegionService {

    /**
     * @description 获取地区下拉
     * @author 黄家力
     * @date 2026/1/5 下午9:04
     * @param  province, city, county
     * @return List<String>
     */
    List<String> getDropdownData(String province, String city, String county);

    /**
     * @description 获取回收站地区下拉
     * @author 黄家力
     * @date 2026/1/5 下午9:04
     * @param  province, city, county
     * @return List<String>
     */
    List<String> getRecycleDropdownData(String province, String city, String county);

    /**
     * @description 查询区域分页列表
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return Page<GetRegionPageVo>
     */
    Page<GetRegionPageVo> getRegionPageList(PageDto pageDto, GetRegionPageDto dto);

    /**
     * @description 添加区域
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return void
     */
    Result<String> addRegion(AddRegionDto dto);
    
    /**  
     * @description 修改区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param dto
     * @return Result<String>
     */
    Result<String> updateRegionById(UpdateRegionByIdDto dto);

    /**
     * @description 删除区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param id
     * @return Result<String>
     */
    Result<String> deleteRegionById(String id);

    /**
     * @description 恢复区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param id
     * @return Result<String>
     */
    Result<String> recoverRegionById(String id);

    /**
     * @description 彻底删除区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param id
      * @return Result<String>
     */
    Result<String> cddeleteRegionById(String id);

    /**
     * @description 批量删除区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param ids 区域id集合
     * @return Result<String>
     */
    Result<String> deleteRegionByIds(List<String> ids);

    /**
     * @description 批量恢复区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param ids 区域id集合
     * @return Result<String>
     */
    Result<String> recoverRegionByIds(List<String> ids);

    /**
     * @description 批量彻底删除区域
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param ids 区域id集合
     * @return Result<String>
     */
    Result<String> cddeleteRegionByIds(List<String> ids);

    /**
     * @description 构建四级区域树（省 -> 市 -> 区 -> 镇）
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @return Result<List<RegionTreeVo>>
     */
    Result<List<RegionTreeVo>> buildRegionTree();

    /**
     * @description 获取区域数据信息
     * @author 黄家力
     * @date 2026/9/12 16:35
     * @param dto
     * @return Result<GetRegionInfoVo>
     */
    Result<GetRegionInfoVo> getRegionInfo(GetRegionInfoDto dto);
}
