package com.gnust.academicbacked.controller;

import com.gnust.academicbacked.pojo.dto.QueryMessageDTO;
import com.gnust.academicbacked.pojo.dto.SendMessageDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.vo.ChatDetailVO;
import com.gnust.academicbacked.pojo.vo.ChatMessageVO;
import com.gnust.academicbacked.pojo.vo.ChatSessionVO;
import com.gnust.academicbacked.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/chat")
@Api(tags = "聊天管理")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/sessions")
    @ApiOperation(value = "获取指定用户的全部会话列表", notes = "包含未读消息数")
    public Result<List<ChatSessionVO>> getSessions(@RequestHeader("Authorization") String token) {
            List<ChatSessionVO> sessions = chatService.getUserSessions(token);
            return Result.success("获取会话列表成功",sessions);
    }

    @DeleteMapping("/session/{sessionId}")
    @ApiOperation("逻辑删除两个用户的会话")
    public Result<ChatSessionVO> deleteSession(@PathVariable Long sessionId,
                                               @RequestHeader("Authorization") String token) {
        ChatSessionVO chatSessionVO = chatService.deleteSession(sessionId, token);
        return Result.success("删除会话成功",chatSessionVO);
    }

    @GetMapping("/session/open/{userId}")
    @ApiOperation(value = "获取/打开指定会话", notes = "加载消息记录")
    public Result<ChatDetailVO> openSession(@PathVariable Long userId, @RequestHeader("Authorization") String token) {
        ChatDetailVO chatDetailVO = chatService.openSession(userId, token);
        return Result.success("获取/打开指定会话成功",chatDetailVO);
    }

    @PostMapping("/message/send")
    @ApiOperation("发送消息")
    public Result<ChatMessageVO> sendMessage(@RequestBody SendMessageDTO sendMessageDTO, @RequestHeader("Authorization") String token) {
        ChatMessageVO chatMessageVO = chatService.sendMessage(sendMessageDTO, token);
        return Result.success("发送消息成功",chatMessageVO);
    }

}