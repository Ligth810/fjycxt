package com.fjycxt.prize.service.impl;

import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.service.UserPointsService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserPointsServiceImpl implements UserPointsService {

    @Resource
    private UserPointsMapper userPointsMapper;

    
}
