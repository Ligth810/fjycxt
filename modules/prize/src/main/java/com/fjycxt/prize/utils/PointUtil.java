package com.fjycxt.prize.utils;

import com.fjycxt.common.core.utils.SpringUtils;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import java.time.LocalDate;
import java.time.ZoneId;

public class PointUtil {

    private static final UserPointsMapper userPointsMapper = SpringUtils.getBean(UserPointsMapper.class);

    private static final ZoneId BIZ_ZONE = ZoneId.of("Asia/Shanghai");

    private static final int DAILY_LIMIT = 200;

    private static final int AMOUNT = 10;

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
            userPointsDo.setTodayPoints(AMOUNT);
            userPointsDo.setTotalPoints(AMOUNT);
            userPointsMapper.insert(userPointsDo);
            return;
        }
        // 第三步：判断 + 条件更新
        boolean isToday = today.equals(row.getLastClaimTime());
        if (!isToday) {
            row.setTodayPoints(AMOUNT);
            row.setTotalPoints(row.getTotalPoints() + AMOUNT);
            row.setLastClaimTime(today);
            userPointsMapper.updateById(row);
        }
        if (isToday && row.getTodayPoints() < DAILY_LIMIT) {
            row.setTodayPoints(row.getTodayPoints() + AMOUNT);
            row.setTotalPoints(row.getTotalPoints() + AMOUNT);
            row.setLastClaimTime(today);
            userPointsMapper.updateById(row);
        }
    }
}
