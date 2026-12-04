package com.fjycxt.api.utils;

import com.fjycxt.api.service.ForLogUtilService;
import com.fjycxt.common.core.utils.SpringUtils;

public class LogUtils {

    private static final ForLogUtilService forLogUtilService = SpringUtils.getBean(ForLogUtilService.class);

    /**
     * 插入操作日志
     */
    public static void insertLog(Long id,String username,String event, Long userTypeDm, String userTypeName, String type,String rate) {
        forLogUtilService.insertLog(id,username,event,userTypeDm,userTypeName,type,rate);
    }
}