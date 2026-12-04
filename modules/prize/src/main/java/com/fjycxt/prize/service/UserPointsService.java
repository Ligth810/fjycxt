package com.fjycxt.prize.service;

import com.fjycxt.prize.pojo.vo.PointsLogVo;
import com.fjycxt.prize.pojo.vo.UserPointsVo;
import java.util.List;

public interface UserPointsService {

    /**
     * @description 查询用户积分
     * @author 黄家力
     * @date 2026/11/21 01:00
     * @return 用户积分
     */
    UserPointsVo getUserPoints();
    
    /**  
     * @description 积分获取明细
     * @author 黄家力
     * @date 2026/11/25 00:12
     * @return List<PointsLogVo>
     */
    List<PointsLogVo> getPointsLog();

    /**
     * @description 用户今日积分获取明细
     * @author 黄家力
     * @date 2026/11/25 00:12
     * @return List<PointsLogVo>
     */
    List<PointsLogVo> getPointsLogToday();

    /**
     * @description 插入积分日志
     * @author 黄家力
     * @date 2026/12/4 15:37
     * @param userId 用户ID
     * @param logStr 积分日志
     */
    void addPointLog(Long userId, String logStr);

    /**
     * @description 尝试增加积分
     * @author 黄家力
     * @date 2026/12/4 15:42
     * @param userId 用户ID
     */
    void tryAddPoint(Long userId);
}
