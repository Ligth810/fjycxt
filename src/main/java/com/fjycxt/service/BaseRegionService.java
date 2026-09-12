package com.fjycxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.pojo.Dto.baseRegion.GetRegionPageDto;
import com.fjycxt.pojo.Vo.baseRegion.GetRegionPageVo;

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
     * @description 查询区域分页列表
     * @author 黄家力
     * @date 2026/9/12 15:14
     * @param dto
     * @return Page<GetRegionPageVo>
     */
    Page<GetRegionPageVo> getRegionPageList(PageDto pageDto, GetRegionPageDto dto);
}
