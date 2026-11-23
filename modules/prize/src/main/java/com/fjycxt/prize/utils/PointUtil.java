package com.fjycxt.prize.utils;

import com.fjycxt.common.core.utils.SpringUtils;
import com.fjycxt.prize.mapper.PointsLogMapper;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.entity.PointsLogDo;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.enums.PointRuleEnum;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class PointUtil {

    private static final UserPointsMapper userPointsMapper = SpringUtils.getBean(UserPointsMapper.class);
    private static final PointsLogMapper pointsLogMapper = SpringUtils.getBean(PointsLogMapper.class);

    private static final ZoneId BIZ_ZONE = ZoneId.of("Asia/Shanghai");

    /**
     * 尝试加积分。不抛异常，用返回值表达结果。
     */
    public static void tryAddPoint(Long userId) {

        LocalDate today = LocalDate.now(BIZ_ZONE);

        // 第一步：查
        UserPointsDo row = userPointsMapper.selectById(userId);

        // 第二步：没有就插
        if (row == null) {
            UserPointsDo userPointsDo = new UserPointsDo();
            userPointsDo.setUserId(userId);
            userPointsDo.setLastClaimTime(today);
            userPointsDo.setTodayPoints(PointRuleEnum.AMOUNT.getNumber());
            userPointsDo.setTotalPoints(PointRuleEnum.AMOUNT.getNumber());
            userPointsDo.setBalancePoints(PointRuleEnum.AMOUNT.getNumber());
            userPointsDo.setUsedPoints(0);
            userPointsMapper.insert(userPointsDo);
            return;
        }
        // 第三步：判断 + 条件更新
        boolean isToday = today.equals(row.getLastClaimTime());
        if (!isToday) {
            row.setTodayPoints(PointRuleEnum.AMOUNT.getNumber());
            row.setTotalPoints(row.getTotalPoints() + PointRuleEnum.AMOUNT.getNumber());
            row.setBalancePoints(row.getBalancePoints() + PointRuleEnum.AMOUNT.getNumber());
            row.setLastClaimTime(today);
            userPointsMapper.updateById(row);
        }
        if (isToday && row.getTodayPoints() < PointRuleEnum.DAILYLIMIT.getNumber()) {
            row.setTodayPoints(row.getTodayPoints() + PointRuleEnum.AMOUNT.getNumber());
            row.setTotalPoints(row.getTotalPoints() + PointRuleEnum.AMOUNT.getNumber());
            row.setBalancePoints(row.getBalancePoints() + PointRuleEnum.AMOUNT.getNumber());
            row.setLastClaimTime(today);
            userPointsMapper.updateById(row);
        }
    }

    public static void addPointLog(Long userId, String logStr) {
        PointsLogDo pointsLogDo = new PointsLogDo();
        pointsLogDo.setUserId(userId);
        pointsLogDo.setPredictRegion(logStr);
        pointsLogDo.setPoints(PointRuleEnum.AMOUNT.getNumber());
        pointsLogDo.setPredictTime(new Date());
        pointsLogMapper.insert(pointsLogDo);
    }
}
