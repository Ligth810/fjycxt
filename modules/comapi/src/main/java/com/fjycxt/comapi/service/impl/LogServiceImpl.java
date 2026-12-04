package com.fjycxt.comapi.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.mapper.LogMapper;
import com.fjycxt.api.pojo.dto.log.GetLogPageListDto;
import com.fjycxt.api.pojo.entity.LogDo;
import com.fjycxt.api.pojo.vo.log.GetLogPageListVo;
import com.fjycxt.api.service.LogUtilService;
import com.fjycxt.comapi.service.LogService;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.Map;

@Service
@Transactional
public class LogServiceImpl implements LogService, LogUtilService {

    @Resource
    private LogMapper logMapper;

    @Override
    public Page<GetLogPageListVo> getLogPageList(GetLogPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer userTypeDm = (Integer) claims.get("userTypeDm");
        String username = (String) claims.get("username");
        Page<GetLogPageListVo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return logMapper.getLogPageList(page, dto, username, Long.valueOf(userTypeDm));
    }

    @Async
    public void insertLog(Long id, String username, String event, Long userTypeDm, String userTypeName, String type, String rate) {
        // 创建日志对象
        LogDo logDo = new LogDo();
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
