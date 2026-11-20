package com.fjycxt.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.entity.LogDo;
import com.fjycxt.api.pojo.dto.log.GetLogPageListDto;
import com.fjycxt.api.pojo.vo.log.GetLogPageListVo;
import com.fjycxt.api.pojo.vo.log.MostPopularAreaVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface LogMapper extends BaseMapper<LogDo> {
    
    /**  
     * @description 获取日志列表
     * @author 黄家力
     * @date 2026/1/2 下午10:37
     * @param dto
     * @return Page<GetLogPageListVo>
     */
    Page<GetLogPageListVo> getLogPageList(Page<GetLogPageListVo> page, GetLogPageListDto dto, String username, Long userTypeDm);
    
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
    @Select("SELECT COUNT(*) FROM event_log WHERE type = 'predict'")
    Integer getPredictCount();
}
