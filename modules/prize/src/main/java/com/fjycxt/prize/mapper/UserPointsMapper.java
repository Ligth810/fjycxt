package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.prize.pojo.dto.GetUserPointsPageDto;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserPointsMapper extends BaseMapper<UserPointsDo> {

    /**
     * @description 查询用户积分
     * @author 黄家力
     * @date 2026/11/21 01:07
     * @param dto
     * @return Page<UserPointsDo>
     */
    Page<UserPointsDo> getUserPointsPage(Page<UserPointsDo> page, @Param("dto") GetUserPointsPageDto dto);

    /**
     * @description 统计用户已使用的积分总和（已抢购、已落实的订单，不含已取消）
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param userId
     * @return Integer
     */
    Integer sumUsedPoints(Long userId);

    /**
     * 查询用户积分记录
     */
    UserPointsDo selectUserPoints(Long userId);
}
