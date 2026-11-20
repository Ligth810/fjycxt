package com.fjycxt.comapi.service;

import com.fjycxt.comapi.pojo.dto.sms.BindPhoneDto;
import com.fjycxt.comapi.pojo.dto.sms.PhoneResetPasswordDto;
import com.fjycxt.comapi.pojo.dto.sms.UnbindPhoneDto;
import com.fjycxt.common.core.domain.Result;

public interface SmsService {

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
