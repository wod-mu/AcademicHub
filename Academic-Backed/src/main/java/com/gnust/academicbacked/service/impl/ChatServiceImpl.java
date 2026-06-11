package com.gnust.academicbacked.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.gnust.academicbacked.mapper.ChatMessageMapper;
import com.gnust.academicbacked.mapper.ChatSessionMapper;
import com.gnust.academicbacked.pojo.dto.SendMessageDTO;
import com.gnust.academicbacked.pojo.entity.ChatMessage;
import com.gnust.academicbacked.pojo.entity.ChatSession;
import com.gnust.academicbacked.pojo.entity.User;
import com.gnust.academicbacked.pojo.vo.ChatDetailVO;
import com.gnust.academicbacked.pojo.vo.ChatMessageVO;
import com.gnust.academicbacked.pojo.vo.ChatSessionVO;
import com.gnust.academicbacked.service.ChatService;
import com.gnust.academicbacked.service.UserService;
import com.gnust.academicbacked.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public List<ChatSessionVO> getUserSessions(String token) {
        // 从token中获取用户消息
        String phone = jwtUtil.getMobileFromToken(token);
        Long userId = userService.getUserIdByMobile(phone);

        // 查询用户的全部会话
        LambdaQueryWrapper<ChatSession> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatSession::getTeacherId, userId)
                .or()
                .eq(ChatSession::getParentId, userId)
                .eq(ChatSession::getIsDeleted, 0);
        List<ChatSession> sessions = chatSessionMapper.selectList(queryWrapper);

        return sessions.stream().map(session -> {
            ChatSessionVO sessionVO = new ChatSessionVO();
            BeanUtils.copyProperties(session, sessionVO);
            sessionVO.setSessionId(session.getId());

            // 设置对方用户信息
            Long otherUserId = session.getTeacherId().equals(userId) ?
                    session.getParentId() : session.getTeacherId();
            sessionVO.setOtherUserId(otherUserId);

            // 获取对方用户信息
            User otherUser = userService.getUserInfo(otherUserId);
            sessionVO.setOtherUserNickname(otherUser.getNickname());
            sessionVO.setOtherUserAvatar(otherUser.getAvatarUrl());

            // 获取未读消息数
            LambdaQueryWrapper<ChatMessage> messageQueryWrapper = new LambdaQueryWrapper<>();
            messageQueryWrapper.eq(ChatMessage::getSessionId, session.getId())
                    .eq(ChatMessage::getReceiverId, userId)
                    .eq(ChatMessage::getIsRead, 0);
            List<ChatMessage> messages = chatMessageMapper.selectList(messageQueryWrapper);
            sessionVO.setUnreadCount(messages.size());
            //获取最后消息
            LambdaQueryWrapper<ChatMessage> lastMessageQueryWrapper = new LambdaQueryWrapper<>();
            lastMessageQueryWrapper.eq(ChatMessage::getSessionId, session.getId())
                    .orderByDesc(ChatMessage::getCreateTime)
                    .last("limit 1");
            ChatMessage lastMessage = chatMessageMapper.selectOne(lastMessageQueryWrapper);
            if (lastMessage != null) {
                sessionVO.setLastMsgContent(lastMessage.getContent());
                sessionVO.setLastMsgType(lastMessage.getMsgType());
                sessionVO.setLastMsgTime(lastMessage.getCreateTime());
            }
            return sessionVO;
        }).collect(Collectors.toList());
    }

    @Override
    public ChatSessionVO deleteSession(Long sessionId, String token) {
        // 获取用户ID
        String phone = jwtUtil.getMobileFromToken(token);
        Long userId = userService.getUserIdByMobile(phone);

        // 检查会话是否存在
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            return null;
        }

        // 检查用户是否有权限删除会话
        if (!session.getTeacherId().equals(userId) && !session.getParentId().equals(userId)) {
            return null;
        }

        // 删除会话
        session.setIsDeleted(1);
        int i = chatSessionMapper.updateById(session);
        if (i == 0) {
            return null;
        }

        // 返回会话信息
        ChatSessionVO sessionVO = new ChatSessionVO();
        BeanUtils.copyProperties(session, sessionVO);
        sessionVO.setSessionId(session.getId());
        return sessionVO;
    }

    @Override
    public ChatDetailVO openSession(Long userId, String token) {
        // 获取用户ID
        String phone = jwtUtil.getMobileFromToken(token);
        Long myId = userService.getUserIdByMobile(phone);
        // 检查会话是否存在(自己:myId, 对方:userId)分别查询
        LambdaQueryWrapper<ChatSession> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatSession::getTeacherId, myId)
                .eq(ChatSession::getParentId, userId)
                .or()
                .eq(ChatSession::getTeacherId, userId)
                .eq(ChatSession::getParentId, myId);
        ChatSession session = chatSessionMapper.selectOne(queryWrapper);
        if (session != null) {
            // 返回聊天记录信息
            ChatDetailVO detailVO = new ChatDetailVO();
            //获取会话信息
            ChatSessionVO sessionVO = new ChatSessionVO();
            sessionVO.setSessionId(session.getId());
            sessionVO.setOtherUserId(userId);
            User otherUser = userService.getUserInfo(userId);
            sessionVO.setOtherUserNickname(otherUser.getNickname());
            sessionVO.setOtherUserAvatar(otherUser.getAvatarUrl());
            //sessionVO.setLastMsgContent();
            //sessionVO.setLastMsgType();
            //sessionVO.setLastMsgTime();
            //sessionVO.setUnreadCount(0);

            //获取消息列表
            LambdaQueryWrapper<ChatMessage> messageQueryWrapper = new LambdaQueryWrapper<>();
            messageQueryWrapper.eq(ChatMessage::getSessionId, session.getId())
                    .orderByAsc(ChatMessage::getCreateTime);
            List<ChatMessage> messages = chatMessageMapper.selectList(messageQueryWrapper);
            List<ChatMessageVO> messageVOS = messages.stream().map(message -> {
                ChatMessageVO messageVO = new ChatMessageVO();
                BeanUtils.copyProperties(message, messageVO);
                messageVO.setMessageId(message.getId());
                //将对方发来的消息设置为已读
                if (message.getSenderId().equals(userId)) {
                    message.setIsRead(1);
                    chatMessageMapper.updateById(message);
                }
                return messageVO;
            }).collect(Collectors.toList());

            detailVO.setSessionInfo(sessionVO);
            detailVO.setMessageList(messageVOS);
            return detailVO;
        }
        // 创建会话
        ChatSession newSession = new ChatSession();
        newSession.setTeacherId(userId);
        newSession.setParentId(myId);
        newSession.setCreateTime(new Date());
        chatSessionMapper.insert(newSession);
        // 返回聊天记录信息
        ChatDetailVO detailVO = new ChatDetailVO();
        //获取会话信息
        ChatSessionVO sessionVO = new ChatSessionVO();
        sessionVO.setSessionId(newSession.getId());
        sessionVO.setOtherUserId(userId);
        User otherUser = userService.getUserInfo(userId);
        sessionVO.setOtherUserNickname(otherUser.getNickname());
        sessionVO.setOtherUserAvatar(otherUser.getAvatarUrl());
        //sessionVO.setLastMsgContent();
        //sessionVO.setLastMsgType();
        //sessionVO.setLastMsgTime();
        //sessionVO.setUnreadCount(0);

        //获取消息列表
        detailVO.setSessionInfo(sessionVO);
        detailVO.setMessageList(Collections.emptyList());
        return detailVO;
    }

    @Override
    public ChatMessageVO sendMessage(SendMessageDTO sendMessageDTO, String token) {
        // 获取用户ID
        String phone = jwtUtil.getMobileFromToken(token);
        Long userId = userService.getUserIdByMobile(phone);
        // 创建消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(sendMessageDTO.getSessionId());
        message.setSenderId(sendMessageDTO.getSenderId());
        message.setReceiverId(sendMessageDTO.getReceiverId());
        message.setMsgType(sendMessageDTO.getMsgType());
        message.setContent(sendMessageDTO.getContent());
        message.setIsWithdraw(0);
        message.setSenderDel(0);
        message.setReceiverDel(0);
        message.setIsRead(0);
        message.setCreateTime(new Date());
        chatMessageMapper.insert(message);
        // 返回消息信息
        ChatMessageVO messageVO = new ChatMessageVO();
        BeanUtils.copyProperties(message, messageVO);
        messageVO.setMessageId(message.getId());
        return messageVO;
    }
}