package com.fjycxt.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.entity.ArticleDo;
import com.fjycxt.api.pojo.dto.ArticleLike.GetLikeArticlePageListDto;
import com.fjycxt.api.pojo.dto.article.GetArticleTotalPageListDto;
import com.fjycxt.api.pojo.dto.article.GetArticleUserPageListDto;
import com.fjycxt.api.pojo.vo.ArticleLike.GetLikeArticlePageListVO;
import com.fjycxt.api.pojo.vo.article.GetArticleTotalPageListVO;
import com.fjycxt.api.pojo.vo.article.GetArticleUserPageListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<ArticleDo> {

    /**
     * @description 获取文章列表
     * @author 黄家力
     * @date 2026/1/3 下午2:46
     * @param dto
     * @return IPage<GetArticleTotalPageListVO>
     */
    Page<GetArticleTotalPageListVO> getArticleTotalPageList(Page<GetArticleTotalPageListVO> page,GetArticleTotalPageListDto dto);

    /**
     * @description 获取个人文章列表
     * @author 黄家力
     * @date 2026/1/3 下午2:54
     * @param dto
     * @return vo
     */
    Page<GetArticleUserPageListVO> getArticleUserPageList(Page<GetArticleUserPageListVO> page, GetArticleUserPageListDto dto, String username);

    /**
     * @description 获取回收站个人文章列表
     * @author 黄家力
     * @date 2026/3/31 下午1:44
     * @param dto
     * @return vo
     */
    Page<GetArticleUserPageListVO> getRecycleArticleUserPageList(Page<GetArticleUserPageListVO> page, GetArticleUserPageListDto dto, String username);

    /**
     * @description 查询文章是否存在
     * @author 黄家力
     * @date 2026/1/3 下午3:01
     * @param title
     */
    @Select("select count(*) from article where title=#{title} and username=#{username}")
    Integer selectArticleIsExist(String title, String username);

    /**
     * @description 获取文章总数
     * @author 黄家力
     * @date 2026/3/4 下午4:50
     */
    @Select("select count(*) from article")
    Integer getArticleTotal();

    /**
     * @description 获取文章列表
     * @author 黄家力
     * @date 2026/1/3 下午2:46
     * @param dto
     * @return Page<GetLikeArticlePageListVO>
     */
    Page<GetLikeArticlePageListVO>  getLikeArticlePageList(Page<GetLikeArticlePageListVO> page, GetLikeArticlePageListDto dto, List<Long> articleIdList);
}
