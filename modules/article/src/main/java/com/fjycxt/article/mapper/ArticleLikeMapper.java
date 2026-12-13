package com.fjycxt.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.article.entity.ArticleLikeDo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleLikeMapper extends BaseMapper<ArticleLikeDo> {
}
