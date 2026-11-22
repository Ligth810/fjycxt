package com.fjycxt.prize.service.impl;

import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.vo.UserPointsVo;
import com.fjycxt.prize.service.UserPointsService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
@Transactional
public class UserPointsServiceImpl implements UserPointsService {

    @Resource
    private UserPointsMapper userPointsMapper;

    @Override
    public UserPointsVo getUserPoints() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        UserPointsDo userPointsDo = userPointsMapper.selectById(userId);
        UserPointsVo userPointsVo = new UserPointsVo();
        if (userPointsDo == null) {
            userPointsVo.setTodayPoints(0);
            userPointsVo.setTotalPoints(0);
            userPointsVo.setBalancePoints(0);
            userPointsVo.setUsedPoints(0);
        } else {
            userPointsVo.setTodayPoints(userPointsDo.getTodayPoints());
            userPointsVo.setTotalPoints(userPointsDo.getTotalPoints());
            userPointsVo.setBalancePoints(userPointsDo.getBalancePoints());
            userPointsVo.setUsedPoints(userPointsDo.getUsedPoints());
        }
        return userPointsVo;
    }
}
