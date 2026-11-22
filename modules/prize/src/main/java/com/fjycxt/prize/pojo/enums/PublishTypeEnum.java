package com.fjycxt.prize.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发布方式
 */
@Getter
@AllArgsConstructor
public enum PublishTypeEnum {

    IMMEDIATE(1L, "立即发布"),

    SCHEDULED(2L, "定时发布");

    private final Long code;

    private final String desc;

    public static boolean isImmediate(Long code) {
        return IMMEDIATE.code.equals(code);
    }

    public static boolean isScheduled(Long code) {
        return SCHEDULED.code.equals(code);
    }
}
