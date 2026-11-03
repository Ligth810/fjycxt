package com.fjycxt.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.api.pojo.Do.SearchDo;
import com.fjycxt.api.pojo.Vo.search.GetUserSearchVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SearchMapper extends BaseMapper<SearchDo> {

    /**
     * @description 获取用户搜索词列表
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     * @return List<GetUserSearchVo>
     */
    @Select("select id,keyword from search where user_id = #{userId} and menu = #{menu}")
    List<GetUserSearchVo> getMySearchList(String userId, String menu);

    /**
     * @description 获取菜单用户搜索词列表
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     * @param menu 菜单
     * @return List<String>
     */
    @Select("select keyword from search where user_id = #{userId} and menu = #{menu}")
    List<String> getMySearchKeywords(String userId, String menu);
}
