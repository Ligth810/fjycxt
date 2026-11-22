package com.fjycxt.basedata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.basedata.pojo.entity.PredictCountDo;
import com.fjycxt.basedata.pojo.vo.baseRegion.MostPopularAreaVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface PredictCountMapper extends BaseMapper<PredictCountDo> {


    /**
     * @description 获取热门区域
     * @author 黄家力
     * @date 2026/11/22 21:10
     */
    @Select("select region_str as area , count from predict_count order by count desc")
    List<MostPopularAreaVO> getMostPopularArea();

    /**
     * @description 获取预测次数
     * @author 黄家力
     * @date 2026/3/5 上午9:48
     * @return Integer
     */
    @Select("SELECT SUM(count) FROM predict_count")
    Integer getPredictCount();
}
