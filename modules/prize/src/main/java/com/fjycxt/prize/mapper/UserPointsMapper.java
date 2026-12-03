package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.prize.pojo.dto.GetUserPointsPageDto;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.vo.UserPointsPageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserPointsMapper extends BaseMapper<UserPointsDo> {

    /**
     * @description 查询用户积分
     * @author 黄家力
     * @date 2026/11/21 01:07
     * @param dto
     * @return Page<UserPointsPageVo>
     */
    Page<UserPointsPageVo> getUserPointsPage(Page<UserPointsPageVo> page, @Param("dto") GetUserPointsPageDto dto);
}
