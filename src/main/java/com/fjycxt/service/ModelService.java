package com.fjycxt.service;

import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.model.PredictVo;

import java.util.List;

public interface ModelService {

    /**
     * @description 预测
     * @author 黄家力
     * @date 2026/3/5 上午9:42
     * @param predictDto
     * @return List<PredictVo>
     */
    List<PredictVo> predict(PredictDto predictDto);
}
