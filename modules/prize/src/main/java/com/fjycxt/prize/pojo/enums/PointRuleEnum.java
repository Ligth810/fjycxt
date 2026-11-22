package com.fjycxt.prize.pojo.enums;

public enum PointRuleEnum {

    DAILYLIMIT(200),

    AMOUNT(10);

    private Integer number;
    PointRuleEnum(Integer number){this.number=number;}
    public Integer getNumber() {
        return number;
    }
    public void setNumber(Integer number) {
        this.number = number;
    }
}
