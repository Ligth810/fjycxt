package com.fjycxt.comapi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.dto.log.GetLogPageListDto;
import com.fjycxt.api.pojo.vo.log.GetLogPageListVo;

public interface LogService {

    /**
     * @description 获取日志数据
     * @author 黄家力
     * @date 2026/1/2 下午10:45
     * @param dto
     * @return IPage<GetLogPageListVo>
     */
    Page<GetLogPageListVo> getLogPageList(GetLogPageListDto dto);
}
