package com.fjycxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.pojo.Dto.housingPrice.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.housingPrice.GetFjxqByIdVo;
import com.fjycxt.pojo.Vo.housingPrice.GetJgqjzbVo;
import com.fjycxt.pojo.Vo.housingPrice.GetMostHeightFjAreaVo;
import com.fjycxt.pojo.Vo.housingPrice.TencentDWFWVo;
import java.util.List;

public interface HousingPriceService {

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
     * @description 彻底删除房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:29
     * @param  id
     * @return Result<String>
     */
    Result<String> cdDeleteFj(String id);

    /**
     * @description 恢复删除房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:31
     * @param  id
     * @return Result<String>
     */
    Result<String> recoverFj(String id);

    /**
     * @description 批量删除房价数据
     * @author 黄家力
     * @date 2026/1/2 下午8:53
     * @param ids 房价数据id集合
     * @return Result<String>
     */
    Result<String> deleteFjByIds(List<String> ids);

    /**
     * @description 批量彻底删除房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:29
     * @param ids 房价数据id集合
     * @return Result<String>
     */
    Result<String> cdDeleteFjByIds(List<String> ids);

    /**
     * @description 批量恢复房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:31
     * @param ids 房价数据id集合
     * @return Result<String>
     */
    Result<String> recoverFjByIds(List<String> ids);

    /**
     * @description 修改房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:10
     * @param dto
     * @return Result<String>
     */
    Result<String> updateFj(UpdateFjDto dto);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:27
     * @param dto
     * @return IPage<GetFjxqByIdVo>
     */
//    Page<GetFjxqByIdVo> getFjPageList(PageParam pageParam, GetFjPageListDto dto);
    Page<GetFjxqByIdVo> getFjPageList(PageDto pageDto, GetFjPageListDto dto);

    /**
     * @description 获取回收站房价数据
     * @author 黄家力
     * @date 2026/10/21
     * @param dto
     * @return Page<GetFjxqByIdVo>
     */
    Page<GetFjxqByIdVo> getFjRecyclePageList(PageDto pageDto, GetFjPageListDto dto);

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
     * @description 批量插入爬虫数据
     * @author 黄家力
     * @date 2026/3/26 下午8:06
     * @param dto
     * @return Result<String>
     */
    Result<String> batchSaveCrawlerData(List<CrawlerDataDto> dto);

    /**
     * @description 获取价格区间占比
     * @author 黄家力
     * @date 2026/3/26 下午11:31
     * @param dto
     * @return List<GetJgqjzbVo>
     */
    List<GetJgqjzbVo> getJgqjzb(GetJgqjzbDto dto);

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWFWVo>
     */
    Result<TencentDWFWVo> getLocation();
}