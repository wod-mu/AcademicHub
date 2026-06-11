package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.dto.SendMessageDTO;
import com.gnust.academicbacked.pojo.vo.ChatDetailVO;
import com.gnust.academicbacked.pojo.vo.ChatMessageVO;
import com.gnust.academicbacked.pojo.vo.ChatSessionVO;

import java.util.List;

public interface ChatService {

    List<ChatSessionVO> getUserSessions(String token);

    ChatSessionVO deleteSession(Long sessionId, String token);

    ChatDetailVO openSession(Long userId, String token);

    ChatMessageVO sendMessage(SendMessageDTO sendMessageDTO, String token);
}