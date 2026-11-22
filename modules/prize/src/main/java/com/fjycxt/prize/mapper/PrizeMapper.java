package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.prize.pojo.dto.GetAdminPrizePageDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.entity.PrizeDo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;

@Mapper
public interface PrizeMapper extends BaseMapper<PrizeDo> {

    /**
     * @description C端奖品分页查询
      * @author 黄家力
      * @date 2026/11/22 16:19
      * @param dto
      * @return Page<PrizeDo>
     */
    Page<PrizeDo> selectPrizePage(Page<PrizeDo> page, @Param("dto") GetPrizePageDto dto);

    /**
     * @description 管理端奖品分页查询
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param dto
     * @return Page<PrizeDo>
     */
    Page<PrizeDo> selectAdminPrizePage(Page<PrizeDo> page, @Param("dto") GetAdminPrizePageDto dto);

    /**
     * @description 最近一个待开抢的奖品查询
     * @author 黄家力
     * @date 2026/11/22 16:19
     * @param now
     * @return PrizeDo
     */
    PrizeDo selectNextStartPrize(@Param("now") Date now);
}
