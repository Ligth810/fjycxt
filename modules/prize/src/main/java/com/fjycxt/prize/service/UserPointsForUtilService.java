package com.fjycxt.prize.service;

import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class UserPointsForUtilService{

    @Resource
    private UserPointsService userPointsService;

    @Async
    public void addPointLog(Long userId, String logStr) {
        userPointsService.addPointLog(userId, logStr);
    }

    @Async
    public void tryAddPoint(Long userId) {
        userPointsService.tryAddPoint(userId);
    }
}
