package com.gnust.academicbacked.controller;


import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.enums.UserType;
import com.gnust.academicbacked.pojo.vo.UserVO;
import com.gnust.academicbacked.service.UserService;
import com.gnust.academicbacked.utils.SmsVerifyCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@Api(tags = "用户模块", value = "用户操作相关接口", description = "用户操作相关接口")
public class UserController {

    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private UserService userService;

    //用户获取登录验证码
    @GetMapping("/user/login/getCode")
    @ApiOperation(value = "获取登录验证码", notes = "用户获取登录验证码")
    public Result<String> getLoginCode(@RequestParam String phone){
        log.info("用户获取登录验证码，手机号：{}", phone);

        //判断手机号是否合法
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error(403,"手机号码格式错误");
        }
        //判断缓存中是否有phone
        if (Boolean.TRUE.equals(redisTemplate.hasKey(phone))) {
            //获取缓存中的验证码
            String code = redisTemplate.opsForValue().get(phone);
            return Result.error(403,"验证码已发送，请稍后再试", code);
        }

        // 调用阿里云短信服务发送验证码
        SmsVerifyCodeUtil smsVerifyCodeUtil = new SmsVerifyCodeUtil();
        //获取验证码
        String code = smsVerifyCodeUtil.generateRandomCode();

        SmsVerifyCodeUtil.SmsResult smsResult = smsVerifyCodeUtil.sendVerifyCode(phone, code, 5);
        // 将验证码保存到redis中
        redisTemplate.opsForValue().set(phone, code, 5, TimeUnit.MINUTES);
        if (smsResult.isSuccess()) {
            return Result.success("验证码已发送", smsResult.getVerifyCode());
        } else {
            return Result.error(403,"验证码发送失败", smsResult.getMessage());
        }
    }

    //用户使用手机号登录
    @PostMapping("/user/login")
    @ApiOperation(value = "用户登录", notes = "用户使用手机号登录")
    public Result<UserVO> login(@RequestParam String phone, @RequestParam String code){
        log.info("用户登录，手机号：{}，验证码：{}", phone, code);
        //判断验证码是否正确
        String cacheCode = redisTemplate.opsForValue().get(phone);
        if (cacheCode == null || !cacheCode.equals(code)) {
            return Result.error(403,"验证码错误");
        }
        //验证码正确，调用用户服务进行登录
        UserVO userVO = userService.login(phone);

        return Result.success("登录成功", userVO);
    }

    //用户登出
    @PostMapping("/user/logout")
    @ApiOperation(value = "用户登出", notes = "用户登出")
    public Result<UserVO> logout(@RequestHeader("Authorization") String token){
        log.info("用户正在退出登录");

        //调用用户服务进行登出
        UserVO logout = userService.logout(token);
        if(logout == null){
            return Result.error(403,"用户未登录", null);
        }
        return Result.success("退出登录成功", logout);
    }

    // 更新用户头像
    @PostMapping("/user/updateAvatar")
    @ApiOperation(value = "更新用户头像", notes = "更新用户头像")
    public Result<String> updateAvatar(@RequestPart MultipartFile avatarImage, @RequestHeader("Authorization") String token) {
        log.info("更新用户头像，头像图片：{}", avatarImage);
        // 调用用户服务更新头像
        String avatarUrl =userService.updateAvatar(avatarImage, token);
        return Result.success("头像更新成功",avatarUrl);
    }

    //用户信息修改
    @PostMapping("/user/update")
    @ApiOperation(value = "用户信息修改", notes = "用户信息修改")
    public Result<UserVO> update(@RequestParam String nickname,
                                 @RequestParam Integer gender, @RequestParam UserType userType,
                                 @RequestParam String description, @RequestHeader("Authorization") String token){
        log.info("用户信息修改，昵称：{}，性别：{}，用户类型：{}，个人简介：{}", nickname, gender, userType, description);
        //调用用户服务进行信息修改
        UserVO userVO = userService.update(nickname, gender, userType, description, token);
        return Result.success("信息修改成功", userVO);
    }

    // 判断token是否有效
    @GetMapping("/user/token/verify")
    @ApiOperation(value = "判断token是否有效", notes = "判断token是否有效")
    public Result<UserVO> verifyToken(@RequestHeader("Authorization") String token){
        log.info("判断token是否有效，token：{}", token);
        //调用用户服务进行token验证
        UserVO userVO = userService.verifyToken(token);
        return Result.success("token验证成功", userVO);
    }

}
