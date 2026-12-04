package com.fjycxt.prize.utils;

import com.fjycxt.common.core.utils.SpringUtils;
import com.fjycxt.prize.service.UserPointsForUtilService;

public class PointUtil {

    private static final UserPointsForUtilService userPointsForUtilService = SpringUtils.getBean(UserPointsForUtilService.class);

    /**
     * 尝试加积分。不抛异常，用返回值表达结果。
     */
    public static void tryAddPoint(Long userId) {
        userPointsForUtilService.tryAddPoint(userId);
    }

    /**
     * 添加积分日志
     */
    public static void addPointLog(Long userId, String logStr) {
        userPointsForUtilService.addPointLog(userId, logStr);
    }
}
