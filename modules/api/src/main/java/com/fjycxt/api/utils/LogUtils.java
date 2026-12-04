package com.fjycxt.api.utils;

import com.fjycxt.api.service.LogUtilService;
import com.fjycxt.common.core.utils.SpringUtils;

public class LogUtils {

    private static final LogUtilService logUtilService = SpringUtils.getBean(LogUtilService.class);

    /**
     * 插入操作日志
     */
    public static void insertLog(Long id,String username,String event, Long userTypeDm, String userTypeName, String type,String rate) {
        logUtilService.insertLog(id,username,event,userTypeDm,userTypeName,type,rate);
    }
}