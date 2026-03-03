package com.fjycxt.service;

import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.fj.GetMonthsXlVo;
import com.fjycxt.pojo.Vo.model.PredictVo;
import java.util.List;
public interface ModelFastApiService {

    List<PredictVo> predict(PredictDto predictDto);

    List<GetMonthsXlVo> getMonthsXl();
}
