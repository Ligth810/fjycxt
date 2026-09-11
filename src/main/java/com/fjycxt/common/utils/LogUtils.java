package com.fjycxt.common.utils;

import com.fjycxt.common.enums.LogRateEnum;
import com.fjycxt.mapper.LogMapper;
import com.fjycxt.pojo.Do.LogDo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.UUID;

@Component
public class LogUtils {

    @Resource
    private LogMapper logMapper;

    /**
     * 插入操作日志
     * @param event 事件描述
     * @param userTypeDm 用户类型代码
     * @param userTypeName 用户类型名称
     * @param type 日志类型
     */
    public void insertLog(String id,String username,String event, Long userTypeDm, String userTypeName, String type,String rate) {
        // 创建日志对象
        LogDo logDo = new LogDo();
        logDo.setId(UUID.randomUUID().toString());
        logDo.setUserId(id);
        logDo.setUsername(username);
        logDo.setUserTypeDm(userTypeDm);
        logDo.setUserTypeName(userTypeName);
        logDo.setTime(new Date());
        logDo.setEvent(event);
        // 设置type，如果为空则默认为"system"
        logDo.setType(type != null && !type.trim().isEmpty() ? type : "system");
        if (rate != null && !rate.trim().isEmpty()) {
            logDo.setRate(rate);
        } else {
            logDo.setRate(LogRateEnum.INFO.getRate());
        }
        // 插入日志
        logMapper.insert(logDo);
    }
}