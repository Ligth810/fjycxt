package com.fjycxt.common.core.enums;

public enum SmsEnum {

    PREFIX_VERIFICATION_CODE("auth:verification:code:"),      // 验证码存储
    PREFIX_VERIFICATION_CODE_FREQUENCY("auth:verification:freq:"); // 频率限制

    private String msg;
    SmsEnum(String msg){this.msg=msg;}
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
