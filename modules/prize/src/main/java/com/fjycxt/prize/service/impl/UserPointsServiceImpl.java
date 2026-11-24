package com.fjycxt.prize.service.impl;

import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.prize.mapper.PointsLogMapper;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.vo.PointsLogVo;
import com.fjycxt.prize.pojo.vo.UserPointsVo;
import com.fjycxt.prize.service.UserPointsService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserPointsServiceImpl implements UserPointsService {

    @Resource
    private UserPointsMapper userPointsMapper;

    @Resource
    private PointsLogMapper pointsLogMapper;

    private static final ZoneId BIZ_ZONE = ZoneId.of("Asia/Shanghai");

    @Override
    public UserPointsVo getUserPoints() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        UserPointsDo userPointsDo = userPointsMapper.selectById(userId);
        UserPointsVo userPointsVo = new UserPointsVo();
        if (userPointsDo == null) {
            userPointsVo.setTotalPoints(0);
            userPointsVo.setTodayPoints(0);
            userPointsVo.setUsedPoints(0);
            userPointsVo.setBalancePoints(0);
            return userPointsVo;
        }

        // last_claim_time 不是今天时，今日获得视为 0
        boolean isToday = LocalDate.now(BIZ_ZONE).equals(userPointsDo.getLastClaimTime());
        userPointsVo.setTotalPoints(userPointsDo.getTotalPoints());
        userPointsVo.setTodayPoints(isToday ? userPointsDo.getTodayPoints() : 0);
        userPointsVo.setUsedPoints(userPointsDo.getUsedPoints());
        userPointsVo.setBalancePoints(userPointsDo.getBalancePoints());
        return userPointsVo;
    }

    @Override
    public List<PointsLogVo> getPointsLog() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        return pointsLogMapper.getPointsLog(userId,null);
    }

    @Override
    public List<PointsLogVo> getPointsLogToday() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        Date today = new Date();
        return pointsLogMapper.getPointsLog(userId, today);
    }
}
