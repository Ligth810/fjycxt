package com.fjycxt.prize.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.prize.pojo.dto.AddPrizeDto;
import com.fjycxt.prize.pojo.dto.GetAdminPrizePageDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.dto.ReschedulePrizeDto;
import com.fjycxt.prize.pojo.vo.PrizeAdminVo;
import com.fjycxt.prize.pojo.vo.PrizeListVo;
import com.fjycxt.prize.pojo.vo.PrizePageVo;
import com.fjycxt.prize.pojo.vo.pointRuleVo;

public interface PrizeService {

    /**
     * @description 添加奖品
     * @author 黄家力
     * @date 2026/11/22 01:39
     * @param dto
     * @return Result<String>
     */
    Result<String> addPrize(AddPrizeDto dto);

    /**
     * @description 积分规则
     * @author 黄家力
     * @date 2026/11/22 16:57
     * @return
     */
    Result<pointRuleVo> getPointRule();

    /**
     * @description 查询C端奖品列表
     * @author 黄家力
     * @date 2026/11/22 16:24
     * @param dto
     * @return Result<PrizePageVo>
     */
    Result<PrizePageVo> getPrizePage(GetPrizePageDto dto);

    /**
     * @description 查询奖品详情
     * @author 黄家力
     * @date 2026/11/22 16:24
     * @param id
     * @return Result<PrizeListVo>
     */
    Result<PrizeListVo> getPrizeDetail(Long id);

    /**
     * @description 查询最近一个待开抢的奖品，用于奖品栏顶部倒计时
     * @author 黄家力
     * @date 2026/11/22 16:24
     * @return Result<PrizeListVo>
     */
    Result<PrizeListVo> getNextStartPrize();

    /**
     * @description 管理端奖品列表
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<Page<PrizeAdminVo>>
     */
    Result<Page<PrizeAdminVo>> getAdminPrizePage(GetAdminPrizePageDto dto);

    /**
     * @description 取消待发布的奖品
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param id
     * @return Result<String>
     */
    Result<String> cancelPublish(Long id);

    /**
     * @description 待发布奖品改期
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<String>
     */
    Result<String> reschedulePublish(ReschedulePrizeDto dto);

    /**
     * @description 立即开抢
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param id
     * @return Result<String>
     */
    Result<String> startNow(Long id);

    /**
     * @description 手动结束抢购
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param id
     * @return Result<String>
     */
    Result<String> endNow(Long id);
}
