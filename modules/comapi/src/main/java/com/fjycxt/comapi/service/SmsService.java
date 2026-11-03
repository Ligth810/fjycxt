package com.fjycxt.comapi.service;

import com.fjycxt.comapi.pojo.Dto.sms.BindPhoneDto;
import com.fjycxt.comapi.pojo.Dto.sms.PhoneResetPasswordDto;
import com.fjycxt.comapi.pojo.Dto.sms.UnbindPhoneDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.comapi.pojo.Dto.sms.PhoneLoginDto;

public interface SmsService {

    /**
    *@Description 发送验证码
    *@param  phone
    *@author 黄家力
    *@date 2026/2/24 16:14
    *@return R<String>
    */
    Result<String> sendCode(String phone);

    /**
    *@Description 手机号登录
    *@param  dto
    *@author 黄家力
    *@date 2026/2/24 16:14
    *@return Result<String>
    */
    Result<String> login(PhoneLoginDto dto);

    /**
     * @description 绑定手机号
     * @author 黄家力
     * @date 2026/2/25 上午9:05
     * @param  dto
     * @return Result<String>
     */
    Result<String> bindPhone(BindPhoneDto dto);

    /**
     * @description 解绑手机号
     * @author 黄家力
     * @date 2026/2/25 上午9:32
     * @param  dto
     * @return Result<String>
     */
    Result<String> unbindPhone(UnbindPhoneDto dto);

    /**
     * @description 重置密码
     * @author 黄家力
     * @date 2026/3/25 下午3:07
     * @param  dto
     * @return Result<String>
     */
    Result<String> phoneResetPassword(PhoneResetPasswordDto dto);
}
