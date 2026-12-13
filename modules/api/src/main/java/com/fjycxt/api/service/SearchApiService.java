package com.fjycxt.api.service;

import com.fjycxt.api.pojo.dto.search.SearchDto;
import java.util.List;

public interface SearchApiService {

    /**
     * @description 获取菜单用户搜索词列表
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     * @param menu 菜单
     * @return List<String>
     */
    List<String> getMySearchKeywords(Long userId, String menu);

    /**
     * @description 保存用户搜索词
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param searchDto 搜索词
     * @return void
     */
    void saveSearchKeyword(SearchDto searchDto);
}
