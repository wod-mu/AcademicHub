package com.gnust.academicbacked.config;

import com.gnust.academicbacked.filter.LoginInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Slf4j
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("注册登录拦截器");

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 接口文档相关
                        "/doc.html",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/v2/api-docs",
                        "/v3/api-docs",
                        "/webjars/**",
                        "/configuration/ui",
                        "/configuration/security",

                        // 错误页面
                        "/error",
                        "/favicon.ico",

                        // 不需要拦截的接口（根据实际接口调整）

                        //登入接口
                        "/user/login",
                        //获取登入验证码接口
                        "/user/login/getCode",
                        //获取首页轮播图接口
                        "/carousel/getActiveCarouselList",
                        //获取课程列表接口
                        //"/subject/getSubjectList",
                        //获取全部有效家教教师信息接口
                        "/tutor/enable/getAll",
                        //token校验刷新接口
                        "/user/token/verify",
                        //分页获取全部有效家教教师信息接口
                        "/tutor/enable/getAllByPage",
                        //获取全部有效科目信息接口
                        "/subject/getSubjectList",

                        // 静态资源
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/static/**"
                );

        log.info("登录拦截器注册完成");
    }
}