package com.fjycxt.common.core.enums;

public enum MailEnum {

    REDIS_KEY_PREFIX("email:code:");

    private String msg;
    MailEnum(String msg){this.msg=msg;}
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
