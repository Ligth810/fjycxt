package com.fjycxt.common.core.enums;

public enum AiEnum {

    SYSTEM("system"),
    USER("user");

    private String msg;
    AiEnum(String msg){this.msg=msg;}
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
