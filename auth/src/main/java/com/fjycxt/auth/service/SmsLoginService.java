package com.fjycxt.auth.service;

import com.fjycxt.comapi.pojo.Dto.sms.PhoneLoginDto;
import com.fjycxt.common.core.domain.Result;

public interface SmsLoginService {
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
}
