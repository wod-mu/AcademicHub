package com.gnust.academicbacked.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "会话列表VO", description = "会话列表返回数据")
public class ChatSessionVO {

    @ApiModelProperty(value = "会话ID")
    private Long sessionId;

    @ApiModelProperty(value = "对方用户ID")
    private Long otherUserId;

    @ApiModelProperty(value = "对方用户昵称")
    private String otherUserNickname;

    @ApiModelProperty(value = "对方用户头像")
    private String otherUserAvatar;

    @ApiModelProperty(value = "最后消息内容")
    private String lastMsgContent;

    @ApiModelProperty(value = "最后消息类型")
    private Integer lastMsgType;

    @ApiModelProperty(value = "未读消息数")
    private Integer unreadCount;

    @ApiModelProperty(value = "最后消息时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastMsgTime;
}