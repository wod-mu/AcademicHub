package com.gnust.academicbacked.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gnust.academicbacked.pojo.enums.JumpType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@ApiModel(value = "轮播图", description = "轮播图实体")
@TableName("carousel")
public class Carousel {

    @ApiModelProperty(value = "轮播图ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "轮播图标题")
    private String title = "";

    @ApiModelProperty(value = "轮播图图片地址")
    private String imageUrl;

    @ApiModelProperty(value = "轮播图跳转类型 1=小程序 2=H5 3=无跳转")
    private Integer jumpType = 1;

    @ApiModelProperty(value = "轮播图跳转地址")
    private String targetUrl = "";

    @ApiModelProperty(value = "轮播图显示顺序 越小越靠前")
    private Integer displayOrder = 100;

    @ApiModelProperty(value = "是否启用")
    private Boolean isActive = true;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC+8")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC+8")
    private Date updatedAt;

    // 获取跳转类型枚举
    public JumpType getJumpTypeEnum() {
        return JumpType.fromValue(jumpType);
    }

    // 设置跳转类型枚举
    public void setJumpTypeEnum(JumpType jumpType) {
        this.jumpType = jumpType.getValue();
    }
}
