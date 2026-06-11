package com.gnust.academicbacked.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "发送消息DTO", description = "发送消息请求参数")
public class SendMessageDTO {

    @NotNull(message = "会话ID不能为空")
    @ApiModelProperty(value = "会话ID", required = true)
    private Long sessionId;

    @ApiModelProperty(value = "发送者ID")
    private Long senderId;

    @NotNull(message = "接收者ID不能为空")
    @ApiModelProperty(value = "接收者ID", required = true)
    private Long receiverId;

    @NotNull(message = "消息类型不能为空")
    @ApiModelProperty(value = "消息类型(1:文本 2:图片 3:系统通知)", required = true)
    private Integer msgType;

    @NotNull(message = "消息内容不能为空")
    @ApiModelProperty(value = "消息内容", required = true)
    private String content;
}