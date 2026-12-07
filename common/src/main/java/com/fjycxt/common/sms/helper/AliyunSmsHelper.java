package com.fjycxt.common.sms.helper;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teautil.models.RuntimeOptions;
import com.fjycxt.common.core.utils.JsonUtils;
import com.fjycxt.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AliyunSmsHelper {

    private static final Client CLIENT = SpringUtils.getBean(Client.class);

    /**
     * 发送短信
     * @param signName
     * @param templateCode
     * @param phone
     * @param templateParam
     * @return
     */
    public static boolean sendMessage(String signName, String templateCode, String phone, String templateParam) {
        SendSmsVerifyCodeRequest sendSmsVerifyCodeRequest = new SendSmsVerifyCodeRequest()
                .setSignName(signName)
                .setTemplateCode(templateCode)
                .setPhoneNumber(phone)
                .setTemplateParam(templateParam);

        RuntimeOptions runtime = new RuntimeOptions();
        try {
            log.info("==> 开始短信发送, phone: {}, signName: {}, templateCode: {}, templateParam: {}", phone, signName, templateCode, templateParam);
            // 发送短信
            SendSmsVerifyCodeResponse response = CLIENT.sendSmsVerifyCodeWithOptions(sendSmsVerifyCodeRequest, runtime);
            log.info("==> 短信发送成功, response: {}", JsonUtils.toJsonString(response));
            return true;
        } catch (Exception error) {
            log.error("==> 短信发送错误: ", error);
            return false;
        }
    }
}

