package com.gnust.academicbacked.handler;

import com.alibaba.fastjson2.JSON;
import com.gnust.academicbacked.pojo.dto.SendMessageDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.vo.ChatMessageVO;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ChatWebSocketHandler implements WebSocketHandler {

    // 存储用户ID与WebSocketSession的映射关系
    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    /**
     * 建立连接后调用
     */
    @Override
    public void afterConnectionEstablished(@NotNull WebSocketSession session) throws Exception {
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.put(userId, session);
            log.info("用户 {} WebSocket连接建立，当前在线用户数: {}", userId, userSessions.size());

            // 发送连接成功消息
            sendTextMessage(session, createSuccessResult());
        } else {
            log.warn("WebSocket连接建立失败，无法获取用户ID");
            session.close(CloseStatus.NOT_ACCEPTABLE);
        }
    }

    /**
     * 处理接收到的消息
     */
    @Override
    public void handleMessage(@NotNull WebSocketSession session, @NotNull WebSocketMessage<?> message) {
        if (message instanceof TextMessage) {
            String payload = ((TextMessage) message).getPayload();
            log.info("收到WebSocket消息: {}", payload);

            try {
                SendMessageDTO sendMessageDTO = JSON.parseObject(payload, SendMessageDTO.class);
                Long senderId = getUserIdFromSession(session);

                if (senderId == null) {
                    sendTextMessage(session, createErrorResult("用户未认证"));
                    return;
                }

                // 验证消息参数
                if (!validateMessage(sendMessageDTO)) {
                    sendTextMessage(session, createErrorResult("消息参数不完整"));
                    return;
                }

                sendMessageDTO.setSenderId(senderId);

                // 只转发消息，不处理保存逻辑
                forwardMessage(sendMessageDTO);

            } catch (Exception e) {
                log.error("消息处理失败: {}", e.getMessage());
                sendTextMessage(session, createErrorResult("消息格式错误: " + e.getMessage()));
            }
        }
    }

    /**
     * 处理传输错误
     */
    @Override
    public void handleTransportError(@NotNull WebSocketSession session, Throwable exception) {
        log.error("WebSocket传输错误: {}", exception.getMessage());
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
            log.info("用户 {} 因传输错误断开连接，当前在线用户数: {}", userId, userSessions.size());
        }
    }

    /**
     * 连接关闭后调用
     */
    @Override
    public void afterConnectionClosed(@NotNull WebSocketSession session, @NotNull CloseStatus closeStatus) {
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
            log.info("用户 {} WebSocket连接关闭，原因: {}，当前在线用户数: {}",
                    userId, closeStatus.getReason(), userSessions.size());
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 从Session中获取用户ID
     */
    private Long getUserIdFromSession(WebSocketSession session) {
        Map<String, Object> attributes = session.getAttributes();
        return (Long) attributes.get("userId");
    }

    /**
     * 验证消息参数
     */
    private boolean validateMessage(SendMessageDTO sendMessageDTO) {
        return sendMessageDTO.getReceiverId() != null &&
                sendMessageDTO.getMsgType() != null &&
                sendMessageDTO.getContent() != null &&
                !sendMessageDTO.getContent().trim().isEmpty();
    }

    /**
     * 转发消息给接收者
     */
    private void forwardMessage(SendMessageDTO sendMessageDTO) {
        try {
            // 创建消息VO对象用于转发
            ChatMessageVO chatMessageVO = createChatMessageVO(sendMessageDTO);

            // 发送给接收者
            sendMessageToUser(sendMessageDTO.getReceiverId(),
                    createSuccessResult("新消息", chatMessageVO));

            log.info("消息转发成功: 发送者 {}, 接收者 {}",
                    sendMessageDTO.getSenderId(), sendMessageDTO.getReceiverId());

        } catch (Exception e) {
            log.error("转发消息失败: {}", e.getMessage());
            sendMessageToUser(sendMessageDTO.getSenderId(),
                    createErrorResult("消息发送失败: " + e.getMessage()));
        }
    }

    /**
     * 创建ChatMessageVO对象
     */
    private ChatMessageVO createChatMessageVO(SendMessageDTO sendMessageDTO) {
        ChatMessageVO messageVO = new ChatMessageVO();
        messageVO.setMessageId(System.currentTimeMillis());
        messageVO.setSessionId(sendMessageDTO.getSessionId());
        messageVO.setSenderId(sendMessageDTO.getSenderId());
        messageVO.setReceiverId(sendMessageDTO.getReceiverId());
        messageVO.setMsgType(sendMessageDTO.getMsgType());
        messageVO.setContent(sendMessageDTO.getContent());
        messageVO.setIsWithdraw(false);
        messageVO.setIsRead(false);
        messageVO.setCreateTime(new Date());
        return messageVO;
    }

    /**
     * 向指定用户发送文本消息
     */
    public void sendMessageToUser(Long userId, String message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                sendTextMessage(session, message);
                log.debug("向用户 {} 发送消息成功", userId);
            } catch (Exception e) {
                log.error("向用户 {} 发送消息失败: {}", userId, e.getMessage());
                userSessions.remove(userId);
            }
        } else {
            log.debug("用户 {} 不在线，无法实时推送消息", userId);
        }
    }

    /**
     * 发送已保存的消息给相关用户（供Controller调用）
     */
    public void sendSavedMessageToUsers(ChatMessageVO chatMessageVO) {
        // 发送给接收者
        sendMessageToUser(chatMessageVO.getReceiverId(),
                createSuccessResult("新消息", chatMessageVO));

        // 发送给发送者（确认消息已发送）
        sendMessageToUser(chatMessageVO.getSenderId(),
                createSuccessResult("消息发送成功", chatMessageVO));

        log.info("已保存消息推送成功: 消息ID {}, 发送者 {}, 接收者 {}",
                chatMessageVO.getMessageId(), chatMessageVO.getSenderId(), chatMessageVO.getReceiverId());
    }

    /**
     * 发送文本消息到WebSocket会话
     */
    private void sendTextMessage(WebSocketSession session, String message) {
        try {
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                }
            }
        } catch (IOException e) {
            log.error("发送WebSocket消息失败: {}", e.getMessage());
        }
    }

    /**
     * 创建成功响应
     */
    private String createSuccessResult() {
        return JSON.toJSONString(Result.success("连接成功"));
    }

    /**
     * 创建成功响应（带数据）
     */
    private String createSuccessResult(String message, Object data) {
        return JSON.toJSONString(Result.success(message, data));
    }

    /**
     * 创建错误响应
     */
    private String createErrorResult(String message) {
        return JSON.toJSONString(Result.error(message));
    }

    /**
     * 获取在线用户数量
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 获取所有在线用户ID
     */
    public java.util.Set<Long> getOnlineUsers() {
        return userSessions.keySet();
    }

    /**
     * 关闭用户连接
     */
    public void closeUserConnection(Long userId) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.close(CloseStatus.NORMAL);
                userSessions.remove(userId);
                log.info("已关闭用户 {} 的WebSocket连接", userId);
            } catch (IOException e) {
                log.error("关闭用户 {} 的WebSocket连接失败: {}", userId, e.getMessage());
            }
        }
    }
}