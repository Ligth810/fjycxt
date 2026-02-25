package com.fjycxt.service;

import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.model.PredictVo;

import java.util.List;

public interface ModelService {

    List<PredictVo> predict(PredictDto predictDto);
}
