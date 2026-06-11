package com.gnust.academicbacked.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "聊天详情VO", description = "聊天详情返回数据")
public class ChatDetailVO {

    @ApiModelProperty(value = "会话信息")
    private ChatSessionVO sessionInfo;

    @ApiModelProperty(value = "消息列表")
    private List<ChatMessageVO> messageList;

    @ApiModelProperty(value = "是否有更多消息")
    private Boolean hasMore;
}