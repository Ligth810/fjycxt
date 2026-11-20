package com.fjycxt.model.service;

import com.fjycxt.basedata.pojo.vo.housingPrice.GetMonthsXlVo;
import com.fjycxt.model.pojo.dto.CrawlerDto;
import com.fjycxt.model.pojo.dto.PredictDto;
import com.fjycxt.model.pojo.dto.RealAndPredictDto;
import com.fjycxt.model.pojo.vo.CrawlerVo;
import com.fjycxt.model.pojo.vo.ModelMetricsVo;
import com.fjycxt.model.pojo.vo.ModelDetailsVo;
import com.fjycxt.model.pojo.vo.PredictVo;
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

    /**
     * @description 爬虫
     * @author 黄家力
     * @date 2026/3/25 下午9:31
     * @param dto
     * @return List<CrawlerVo>
     */
    List<CrawlerVo> crawler(CrawlerDto dto);

    /**
     * @description 模型指标
     * @author 黄家力
     * @date 2026/10/5 23:17
     * @param realAndPredictDto
     * @return ModelMetricsVo
     */
    ModelMetricsVo getModelMetrics(RealAndPredictDto realAndPredictDto);

    /**
     * @description 模型预测明细
     * @author 黄家力
     * @date 2026/10/5 23:17
     * @param realAndPredictDto
     * @return List<ModelDetailsVo>
     */
    List<ModelDetailsVo> getModelDetails(RealAndPredictDto realAndPredictDto);
}
