package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.prize.pojo.entity.PrizeUserQuotaDo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrizeUserQuotaMapper extends BaseMapper<PrizeUserQuotaDo> {

    /**
     * @description 查询单个用户对某个奖品的限购计数
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param prizeId
     * @param userId
     * @return PrizeUserQuotaDo
     */
    PrizeUserQuotaDo selectQuota(@Param("prizeId") Long prizeId, @Param("userId") Long userId);

    /**
     * @description 批量查询用户对多个奖品的限购计数
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param userId
     * @param prizeIds
     * @return List<PrizeUserQuotaDo>
     */
    List<PrizeUserQuotaDo> selectQuotaList(@Param("userId") Long userId, @Param("prizeIds") List<Long> prizeIds);
}
