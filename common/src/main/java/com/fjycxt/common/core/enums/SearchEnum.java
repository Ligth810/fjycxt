package com.fjycxt.common.core.enums;

public enum SearchEnum {

    CHAT("chat"), // 聊天搜索
    ARTICLE("article"), // 文章搜索
    USER("user"); // 用户搜索

    private String msg;
    SearchEnum(String msg){this.msg=msg;}
    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
