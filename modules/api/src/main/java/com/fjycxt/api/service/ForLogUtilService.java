package com.fjycxt.api.service;

import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ForLogUtilService{

    @Resource
    private LogUtilService logUtilService;

    @Async
    public void insertLog(Long id, String username, String event, Long userTypeDm, String userTypeName, String type, String rate) {
        logUtilService.insertLog(id, username, event, userTypeDm, userTypeName, type, rate);
    }
}
