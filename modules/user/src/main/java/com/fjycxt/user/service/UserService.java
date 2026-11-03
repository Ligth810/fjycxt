package com.fjycxt.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.user.pojo.Dto.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.user.pojo.Vo.GetUserListVo;
import com.fjycxt.user.pojo.Vo.UserInfoByUsernameVo;
import com.fjycxt.user.pojo.Vo.UserInfoVo;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface UserService {


    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/1 上午1:03
     * @param dto
     * @return vo
     */
    Page<GetUserListVo> getUserList(PageParam pageParam, GetUserListDto dto);

    /**
     * @description 获取用户回收站列表
     * @author 黄家力
     * @date 2026/3/30 下午1:45
     * @param dto
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserRecycleList(PageParam pageParam, GetUserListDto dto);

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

    /**
     * @description 注册
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @param dto
     * @return Result<String>
     */
    Result<String> register(UserRegisterDto dto);

    /**
     * @description 登出
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @param token
     * @return Result<String>
     */
    Result<String> logout(String token);

    /**
     * @description 获取用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @return Result<User>
     */
    UserInfoVo getUserInfo();

    /**
     * @description 更新用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @param dto
     * @return Result<String>
     */
    Result<String> updateUserInfo(UpdateInfoDto dto);

    /**
     * @description 超级管理员删除用户
     * @author 黄家力
     * @date 2025/12/28 下午10:22
     * @param id
     * @return Result<String>
     */
    Result<String> deleteUserByAdmin(String id);

    /**
     * @description 超级管理员恢复用户
     * @author 黄家力
     * @date 2026/3/30 下午1:27
     * @param  id
     * @return Result<String>
     */
    Result<String> recoverUserByAdmin(String id);

    /**
     * @description 管理员删除用户
     * @author 黄家力
     * @date 2026/3/30 下午12:34
     * @param  id
     * @return  Result<String>
     */
    Result<String> deleteUser(String id);

    /**
     * @description 超级管理员批量删除用户
     * @author 黄家力
     * @date 2025/12/28 下午10:22
     * @param ids 用户id集合
     * @return Result<String>
     */
    Result<String> deleteUsersByAdmin(List<String> ids);

    /**
     * @description 超级管理员批量恢复用户
     * @author 黄家力
     * @date 2026/3/30 下午1:27
     * @param ids 用户id集合
     * @return Result<String>
     */
    Result<String> recoverUsersByAdmin(List<String> ids);

    /**
     * @description 管理员批量删除用户
     * @author 黄家力
     * @date 2026/3/30 下午12:34
     * @param ids 用户id集合
     * @return Result<String>
     */
    Result<String> deleteUsers(List<String> ids);

    /**
     * @description 修改密码
     * @author 黄家力
     * @date 2025/12/28 下午10:43
     * @param dto, token
     * @return Result<String>
     */
    Result<String> updatePassword(UpdatePasswordDto dto, String token);

    /**
     * @description 修改头像
     * @author 黄家力
     * @date 2025/12/28 下午11:38
     * @param avatarUrl
     * @return void
     */
    void updateAvatar(String avatarUrl);

    /**
     * @description 超级管理员设置系统管理员
     * @author 黄家力
     * @date 2026/1/1 上午2:31
     * @param id
     * @return Result<String>
     */
    Result<String> addSystemAdmin(String id);

    /**
     * @description 超级管理员撤销系统管理员
     * @author 黄家力
     * @date 2026/1/1 上午2:31
     * @return List<User>
     */
    Result<String> removeSystemAdmin(String id);

    /**
     * @description 清除登录时间限制
     * @author 黄家力
     * @date 2026/1/8 下午7:00
     * @param username 用户名
     * @return 操作结果
     */
    Result<String> resetLoginFailure(String username);

    /**
     * @description 管理员添加用户
     * @author 黄家力
     * @date 2026/1/8 下午8:30
     * @param dto
     * @return Result<String>
     */
    Result<String> addUser(AddUserDto dto);

    /**
     * @description 管理员重置用户密码
     * @author 黄家力
     * @date 2026/1/10 下午3:10
     * @param  username
     * @return  Result<String>
     */
    Result<String> resetUserPassword(String username);

    /**
     * @description 禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return Result<String>
     */
    Result<String> disableUser(String id);

    /**
     * @description 取消禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return Result<String>
     */
    Result<String> cancelDisableUser(String id);

    /**
     * @description 根据用户名获取用户信息
     * @author 黄家力
     * @date 2026/7/31 00:48
     * @param username
     * @return Result<UserInfoByUsernameVo>
     */
    Result<UserInfoByUsernameVo> getUserInfoByUsername(String username);

    /**
     * @description 密码注销账号
     * @author 黄家力
     * @date 2026/8/19 14:37
     * @param password, captcha, captchaKey, token
     * @return Result<String>
     */
    Result<String> deleteByPassword(String password, String captcha, String captchaKey, String token);

    /**
     * @description 短信注销账号
     * @author 黄家力
     * @date 2026/8/19 14:37
     * @param code, token
     * @return Result<String>
     */
    Result<String> deleteByPhone(String phone, String code, String token);
}
