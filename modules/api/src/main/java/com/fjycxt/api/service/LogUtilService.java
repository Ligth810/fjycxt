package com.fjycxt.api.service;

public interface LogUtilService {

    /**
     * @description 插入日志
     * @author 黄家力
     * @date 2026/12/4 15:55
     * @param id 用户ID
     * @param username 用户名
     * @param event 事件类型
     * @param userTypeDm 用户类型代码
     * @param userTypeName 用户类型名称
     * @param type 事件类型
     * @param rate 事件级别
     */
    void insertLog(Long id,String username,String event, Long userTypeDm, String userTypeName, String type,String rate);
}
