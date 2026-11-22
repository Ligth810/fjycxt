package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.prize.pojo.dto.GetAdminOrderPageDto;
import com.fjycxt.prize.pojo.entity.PrizeOrderDo;
import com.fjycxt.prize.pojo.vo.AdminOrderVo;
import com.fjycxt.prize.pojo.vo.OrderVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PrizeOrderMapper extends BaseMapper<PrizeOrderDo> {

    /**
     * @description 我的抢购记录分页
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param userId
     * @return Page<OrderVo>
     */
    Page<OrderVo> selectMyOrderPage(Page<OrderVo> page, @Param("userId") Long userId);

    /**
     * @description 管理端兑换订单分页
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param dto
     * @return Page<AdminOrderVo>
     */
    Page<AdminOrderVo> selectAdminOrderPage(Page<AdminOrderVo> page, @Param("dto") GetAdminOrderPageDto dto);
}
