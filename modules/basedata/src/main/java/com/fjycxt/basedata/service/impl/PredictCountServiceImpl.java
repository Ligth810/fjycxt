package com.fjycxt.basedata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.basedata.mapper.PredictCountMapper;
import com.fjycxt.basedata.pojo.entity.PredictCountDo;
import com.fjycxt.basedata.service.PredictCountService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PredictCountServiceImpl implements PredictCountService {

    @Resource
    private PredictCountMapper predictCountMapper;

    @Async
    @Override
    public void insertPredictCount(String regionStr) {
        PredictCountDo predictCountDo = predictCountMapper.selectOne(new LambdaQueryWrapper<PredictCountDo>().eq(PredictCountDo::getRegionStr, regionStr));
        if (predictCountDo == null) {
            predictCountDo = new PredictCountDo();
            predictCountDo.setRegionStr(regionStr);
            predictCountDo.setCount(1);
            predictCountMapper.insert(predictCountDo);
        } else {
            predictCountDo.setCount(predictCountDo.getCount() + 1);
            predictCountMapper.updateById(predictCountDo);
        }
    }
}
