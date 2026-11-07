package com.fjycxt.auth.service;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.user.pojo.Dto.PasswordLoginDto;
import jakarta.servlet.http.HttpServletResponse;

public interface PasswordLoginService {

    /**
     * @description 登录
     * @author 黄家力
     * @date 2025/12/28 下午8:55
     * @param dto
     * @return Result<String>
     */
    Result<String> passwordLogin(PasswordLoginDto dto);

    /**
     * @description 用户登录（简单模式，无验证码）
     * @author 黄家力
     * @date 2026/3/11
     * @param username 用户名
     * @param password 密码
     */
    Result<String> simpleLogin(String username, String password);

    /**
     *@Description 获取线段干扰的验证码（图片流方式）
     *@param response HttpServletResponse，用于输出图片流
     *@author 黄家力
     *@date 2025/12/30 11:11
     */
    void getLineCaptchaStream(HttpServletResponse response);
}
