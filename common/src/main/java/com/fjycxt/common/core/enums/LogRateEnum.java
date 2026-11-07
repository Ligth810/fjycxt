package com.fjycxt.common.core.enums;

public enum LogRateEnum {

    /**
     * 调试日志
     **/
    DEBUG("DEBUG"),
    /**
     * 信息日志
     **/
    INFO("INFO"),
    /**
     * 警告日志
     **/
    WARN("WARN"),
    /**
     * 错误日志
     **/
    ERROR("ERROR");

    private String rate;
    LogRateEnum(String rate) {
        this.rate = rate;
    }
    public String getRate() {
        return rate;
    }
    public void setRate(String rate) {
        this.rate = rate;
    }
}
