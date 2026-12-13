package com.fjycxt.comapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.comapi.dto.log.GetLogPageListDto;
import com.fjycxt.comapi.entity.LogDo;
import com.fjycxt.comapi.vo.log.GetLogPageListVo;
import org.apache.ibatis.annotations.Mapper;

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
}
