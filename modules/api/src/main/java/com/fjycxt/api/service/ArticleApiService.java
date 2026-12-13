package com.fjycxt.api.service;

import java.util.List;

public interface ArticleApiService {

    /**
     * @description 根据用户id彻底删除文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     */
    void cdDeleteUserArticle(Long userId);

    /**
     * @description 根据用户id恢复文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     */
    void recoverUserArticle(Long userId);

    /**
     * @description 根据用户id逻辑删除文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     */
    void deleteUserArticle(Long userId);

    /**
     * @description 根据用户id批量彻底删除文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userIds 用户id集合
     */
    void cdDeleteUsersArticle(List<Long> userIds);

    /**
     * @description 根据用户id批量恢复文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userIds 用户id集合
     */
    void recoverUsersArticle(List<Long> userIds);

    /**
     * @description 根据用户id批量逻辑删除文章
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userIds 用户id集合
     */
    void deleteUsersArticle(List<Long> userIds);
}
