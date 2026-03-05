package com.fjycxt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Dto.log.GetLogPageListDto;
import com.fjycxt.pojo.Vo.log.GetLogPageListVo;
import com.fjycxt.pojo.Vo.log.MostPopularAreaVO;

import java.util.List;

public interface LogService {

    /**
     * @description 获取日志数据
     * @author 黄家力
     * @date 2026/1/2 下午10:45
     * @param dto
     * @return IPage<GetLogPageListVo>
     */
    IPage<GetLogPageListVo> getLogPageList(GetLogPageListDto dto);

    /**
     * @description 获取最受欢迎的地区
     * @author 黄家力
     * @date 2026/3/5 上午9:40
     * @return List<MostPopularAreaVO>
     */
    List<MostPopularAreaVO> getMostPopularArea();

    /**
     * @description 获取预测次数
     * @author 黄家力
     * @date 2026/3/5 上午9:48
     * @return Integer
     */
    Integer getPredictCount();
}
