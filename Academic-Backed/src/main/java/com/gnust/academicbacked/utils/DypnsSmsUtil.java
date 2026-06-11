package com.gnust.academicbacked.utils;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teaopenapi.models.Config;

public class DypnsSmsUtil {

    // 创建客户端
    public static Client createClient() throws Exception {

        Config config = new Config()
                .setAccessKeyId("<YOUR_ALIYUN_ACCESS_KEY_ID>")
                .setAccessKeySecret("<YOUR_ALIYUN_ACCESS_KEY_SECRET>");
        config.endpoint = "dypnsapi.aliyuncs.com";

        return new Client(config);
    }

    public static SendSmsVerifyCodeResponse sendSmsVerifyCode() throws Exception {
        Client client = createClient();
        SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                .setPhoneNumber("<YOUR_PHONE_NUMBER>")
                .setSignName("<YOUR_SMS_SIGN_NAME>")
                .setTemplateCode("<YOUR_SMS_TEMPLATE_CODE>")
                .setTemplateParam("{\"code\":\"" + 123456 + "\", \"min\":\"5\"}")
                .setCodeLength(6L)
                .setValidTime(5L);
        return client.sendSmsVerifyCode(request);
    }

    public static void main(String[] args) throws Exception {
            SendSmsVerifyCodeResponse response = sendSmsVerifyCode();
    }
}