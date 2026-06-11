package com.gnust.academicbacked.utils;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 阿里云短信验证码工具类
 * 封装发送短信验证码功能
 */
@Component
public class SmsVerifyCodeUtil {

    private final String accessKeyId="<YOUR_ALIYUN_ACCESS_KEY_ID>";

    private final String accessKeySecret="<YOUR_ALIYUN_ACCESS_KEY_SECRET>";

    private final String signName="<YOUR_SMS_SIGN_NAME>";

    private final String templateCode="<YOUR_SMS_TEMPLATE_CODE>";

    private final String endpoint="dypnsapi.aliyuncs.com";

    /**
     * 创建阿里云客户端
     */
    private Client createClient() throws Exception {
        Config config = new Config()
                .setAccessKeyId(this.accessKeyId)
                .setAccessKeySecret(this.accessKeySecret);
        config.endpoint = endpoint;

        return new Client(config);
    }

    /**
     * 生成6位随机验证码
     */
    public String generateRandomCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }


    /**
     * 发送短信验证码
     *
     * @param phoneNumber 手机号码
     * @param validTime   有效时间
     * @return 发送结果
     */
    public SmsResult sendVerifyCode(String phoneNumber, String verifyCode, int validTime) {
        try {
            // 发送短信
            SendSmsVerifyCodeResponse response = doSendSms(phoneNumber, verifyCode, validTime);

            // 处理响应
            if ("OK".equals(response.getBody().getCode())) {

                return SmsResult.success(verifyCode, response.getBody().getRequestId());
            } else {
                return SmsResult.fail(response.getBody().getMessage());
            }
        } catch (Exception e) {
            return SmsResult.fail("发送异常: " + e.getMessage());
        }
    }

    /**
     * 实际执行短信发送
     */
    private SendSmsVerifyCodeResponse doSendSms(String phoneNumber, String verifyCode, int validTime) throws Exception {
        Client client = createClient();

        // 构建模板参数
        String templateParam = String.format("{\"code\":\"%s\", \"min\":\"%d\"}", verifyCode, validTime);

        SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                .setPhoneNumber(phoneNumber)
                .setSignName(signName)
                .setTemplateCode(templateCode)
                .setTemplateParam(templateParam)
                .setCodeLength(6L)
                .setValidTime((long) validTime);

        return client.sendSmsVerifyCode(request);
    }

    /**
     * 短信发送结果封装类
     */
    @Getter
    public static class SmsResult {
        // Getter方法
        private boolean success;
        private String code;
        private String message;
        private String verifyCode;
        private String requestId;

        // 成功结果
        public static SmsResult success(String verifyCode, String requestId) {
            SmsResult result = new SmsResult();
            result.success = true;
            result.code = "OK";
            result.verifyCode = verifyCode;
            result.requestId = requestId;
            result.message = "发送成功";
            return result;
        }

        // 失败结果
        public static SmsResult fail(String message) {
            SmsResult result = new SmsResult();
            result.success = false;
            result.code = "SEND_FAILED";
            result.message = message;
            return result;
        }

        // toString方法
        @Override
        public String toString() {
            return "SmsResult{" +
                    "success=" + success +
                    ", code='" + code + '\'' +
                    ", message='" + message + '\'' +
                    ", verifyCode='" + verifyCode + '\'' +
                    ", requestId='" + requestId + '\'' +
                    '}';
        }
    }

    public static void main(String[] args) {
        SmsVerifyCodeUtil util = new SmsVerifyCodeUtil();
    }
}