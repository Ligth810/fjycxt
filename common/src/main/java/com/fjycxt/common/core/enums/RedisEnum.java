package com.fjycxt.common.core.enums;

public enum RedisEnum {

    LOCATION("location"),
    REGION_TREE_ALL("region:tree:all"),
    SECKILL_REQUEST("prize:seckill:req:");

    private String key;
    RedisEnum(String key){this.key=key;}
    public String getKey() {
        return key;
    }
    public void setKey(String key) {
        this.key = key;
    }
}
