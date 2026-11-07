package com.fjycxt.common.core.enums;

public enum ResetPasswordEnum {

    PASSWORD("##password2026");

    private String msg;
    ResetPasswordEnum(String msg){this.msg=msg;}
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
