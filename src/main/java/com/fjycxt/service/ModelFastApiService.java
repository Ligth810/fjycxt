package com.fjycxt.service;

import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.pojo.Vo.fj.GetMonthsXlVo;
import com.fjycxt.pojo.Vo.model.PredictVo;
import java.util.List;

public interface ModelFastApiService {

    /**
     * @description 预测
     * @author 黄家力
     * @date 2026/3/5 上午9:33
     * @param predictDto
     * @return List<PredictVo>
     */
    List<PredictVo> predict(PredictDto predictDto);

    /**
     * @description 获取月份数据
     * @author 黄家力
     * @date 2026/3/5 上午9:33
     * @return List<GetMonthsXlVo>
     */
    List<GetMonthsXlVo> getMonthsXl();
}
