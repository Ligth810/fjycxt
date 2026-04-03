package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Do.UrlDo;
import com.fjycxt.pojo.Dto.url.GetUrlDto;
import com.fjycxt.pojo.Vo.url.GetUrlVo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UrlMapper extends BaseMapper<UrlDo> {

    /**
     * @description 获取url
     * @author 黄家力
     * @date 2026/4/2 下午3:39
     * @param dto 获取url参数dto
     * @return String
     */
    GetUrlVo getUrl(GetUrlDto dto);
}
