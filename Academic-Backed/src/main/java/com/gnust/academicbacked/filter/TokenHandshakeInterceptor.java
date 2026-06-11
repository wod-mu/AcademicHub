package com.gnust.academicbacked.filter;

import com.gnust.academicbacked.service.UserService;
import com.gnust.academicbacked.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.security.Principal;
import java.util.Map;

@Slf4j
@Component
public class TokenHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Override
    public boolean beforeHandshake(@NotNull ServerHttpRequest request,
                                   @NotNull ServerHttpResponse response,
                                   @NotNull WebSocketHandler wsHandler,
                                   @NotNull Map<String, Object> attributes) throws Exception {

        log.info("WebSocket握手请求: {}", request.getURI());

        // 从请求参数中获取token
        String query = request.getURI().getQuery();
        if (query == null || !query.contains("token=")) {
            log.warn("WebSocket连接缺少token参数");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        // 解析token参数
        String token = extractTokenFromQuery(query);
        if (token == null || token.trim().isEmpty()) {
            log.warn("WebSocket连接token参数为空");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        // 验证token
        try {
            String mobile = jwtUtil.getMobileFromToken(token);
            if (mobile == null) {
                log.warn("WebSocket连接token解析失败");
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }

            // 检查token是否过期
            if (jwtUtil.isTokenExpired(token)) {
                log.warn("WebSocket连接token已过期");
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }

            // 根据手机号获取用户ID
            Long userId = userService.getUserIdByMobile(mobile);
            if (userId == null) {
                log.warn("WebSocket连接用户不存在: {}", mobile);
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }

            // 将用户信息存入attributes，供WebSocketHandler使用
            attributes.put("userId", userId);
            attributes.put("mobile", mobile);
            attributes.put("token", token);

            log.info("WebSocket Token验证成功，用户: {}, ID: {}", mobile, userId);
            return true;

        } catch (Exception e) {
            log.error("WebSocket Token验证失败: {}", e.getMessage());
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterHandshake(@NotNull ServerHttpRequest request,
                               @NotNull ServerHttpResponse response,
                               @NotNull WebSocketHandler wsHandler,
                               Exception exception) {
        // 握手成功后调用
        if (exception != null) {
            log.error("WebSocket握手失败: {}", exception.getMessage());
        } else {
            Principal principal = request.getPrincipal();
            if (principal != null) {
                log.info("WebSocket握手成功，用户ID: {}", principal.getName());
            }

        }
    }

    /**
     * 从查询字符串中提取token
     */
    private String extractTokenFromQuery(String query) {
        try {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2 && "token".equals(keyValue[0])) {
                    return keyValue[1];
                }
            }
            return null;
        } catch (Exception e) {
            log.error("解析token参数失败: {}", e.getMessage());
            return null;
        }
    }
}