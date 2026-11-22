package com.fjycxt.prize.pojo.enums;

import com.fjycxt.prize.pojo.entity.PrizeDo;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Date;

/**
 * 商品状态
 */
@Getter
@AllArgsConstructor
public enum PrizeStatusEnum {

    PENDING(0L, "待发布"),

    ON_SALE(1L, "抢购中"),

    SOLD_OUT(2L, "已售罄"),

    ENDED(3L, "已结束");

    private final Long code;

    private final String desc;

    public static String descOf(Long code) {
        if (code == null) {
            return "";
        }
        for (PrizeStatusEnum item : values()) {
            if (item.code.equals(code)) {
                return item.desc;
            }
        }
        return "";
    }

    /**
     * 按当前时间与库存计算有效状态，保证定时任务尚未落库时读接口也不会出错。
     */
    public static PrizeStatusEnum compute(PrizeDo prize, Date now) {
        if (prize == null) {
            return PENDING;
        }
        // 手动结束或已结束，直接以库中状态为准
        if (ENDED.code.equals(prize.getStatus())) {
            return ENDED;
        }
        // 售罄优先于结束
        if (prize.getStock() != null && prize.getStock() <= 0) {
            return SOLD_OUT;
        }
        if (prize.getEndTime() != null && !now.before(prize.getEndTime())) {
            return ENDED;
        }
        if (ON_SALE.code.equals(prize.getStatus())
                || (prize.getPublishTime() != null && !now.before(prize.getPublishTime()))) {
            return ON_SALE;
        }
        return PENDING;
    }
}
