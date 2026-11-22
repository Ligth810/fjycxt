package com.fjycxt.prize.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 抢购订单状态
 */
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    PURCHASED(0L, "已抢购"),

    CANCELED(1L, "已取消"),

    /**
     * 管理员已发放奖品
     */
    ISSUED(2L, "已发放");

    private final Long code;

    private final String desc;

    public static String descOf(Long code) {
        if (code == null) {
            return "";
        }
        for (OrderStatusEnum item : values()) {
            if (item.code.equals(code)) {
                return item.desc;
            }
        }
        return "";
    }
}
