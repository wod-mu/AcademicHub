package com.gnust.academicbacked.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.gnust.academicbacked.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {


    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        log.info("拦截请求: {} {}", method, requestURI);

        // 验证令牌
        //JwtUtil jwtUtil = new JwtUtil();
        String token = request.getHeader("Authorization");

        //log.info("原始Authorization头: {}", token);

        if (token != null && !token.trim().isEmpty()) {
            try {
                // 移除可能的 "Bearer " 前缀
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                    //log.info("移除Bearer前缀后: {}", token);
                }

                DecodedJWT verified = jwtUtil.verifyToken(token);
                log.info("Token验证成功");
                String phone = verified.getSubject();
                if (phone != null && !phone.trim().isEmpty()) {
                    log.info("用户已登录, 用户名: {}", phone);
                    return true;
                }
            } catch (Exception e) {
                log.warn("Token验证失败: {}", e.getMessage());
            }
        }

        // 未通过验证
        log.warn("未授权访问: {} {}", method, requestURI);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"data\":null}");
        return false;
    }
}