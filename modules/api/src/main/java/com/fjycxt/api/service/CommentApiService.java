package com.fjycxt.api.service;

import java.util.List;

public interface CommentApiService {

    /**
     * @description 根据用户id删除评论
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param userId 用户id
     */
    void deleteUserComment(Long userId);

    /**
     * @description 根据用户id批量删除评论
     * @author 黄家力
     * @date 2026/10/26 21:47
     * @param ids 用户id集合
     */
    void deleteUsersComment(List<Long> ids);
}
