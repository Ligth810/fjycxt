package com.fjycxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.fj.GetJgqjzbVo;
import com.fjycxt.pojo.Vo.fj.GetMostHeightFjAreaVo;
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
     * @description 彻底删除房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:29
     * @param  id
     * @return Result<String>
     */
    Result<String> CdDeleteFj(String id);

    /**
     * @description 恢复删除房价数据
     * @author 黄家力
     * @date 2026/3/30 下午2:31
     * @param  id
     * @return Result<String>
     */
    Result<String> recoverFj(String id);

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
     * @return IPage<FjDo>
     */
//    Page<FjDo> getFjPageList(PageParam pageParam, GetFjPageListDto dto);
    Page<FjDo> getFjPageList(PageDto pageDto, GetFjPageListDto dto);

    /**
     * @description 获取回收站数据
     * @author 黄家力
     * @date 2026/3/27 下午8:51
     * @param dto
     * @return FjDo
     */
    Page<FjDo> getFjRecyclePageList(GetFjPageListDto dto);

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
}
