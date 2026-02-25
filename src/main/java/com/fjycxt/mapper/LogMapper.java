package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.LogDo;
import com.fjycxt.pojo.Dto.log.GetLogPageListDto;
import com.fjycxt.pojo.Vo.log.GetLogPageListVo;

public interface LogMapper extends BaseMapper<LogDo> {
    
    /**  
     * @description 获取日志列表
     * @author 黄家力
     * @date 2026/1/2 下午10:37
     * @param dto
     * @return IPage<GetLogPageListVo>
     */
    IPage<GetLogPageListVo> getLogPageList(IPage<GetLogPageListVo> page, GetLogPageListDto dto, String username,Long userTypeDm);
}
