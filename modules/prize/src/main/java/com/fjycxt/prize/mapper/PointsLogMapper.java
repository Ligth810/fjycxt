package com.fjycxt.prize.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.prize.pojo.vo.PointsLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.fjycxt.prize.pojo.entity.PointsLogDo;
import java.util.Date;
import java.util.List;

@Mapper
public interface PointsLogMapper extends BaseMapper<PointsLogDo> {


    /**
     * @description 积分获取明细
     * @author 黄家力
     * @date 2026/11/25 00:12
     * @return List<PointsLogVo>
     */
    List<PointsLogVo> getPointsLog(@Param("userId") Long userId, @Param("date") Date date);
}
