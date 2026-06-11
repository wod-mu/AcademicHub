package com.gnust.academicbacked.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "轮播图VO", description = "轮播图视图对象")
public class CarouselVO {
    @ApiModelProperty(value = "轮播图ID")
    private Integer id;
    @ApiModelProperty(value = "轮播图标题")
    private String title;
    @ApiModelProperty(value = "轮播图图片URL")
    private String imageUrl;
    @ApiModelProperty(value = "轮播图跳转类型")
    private Integer jumpType;
    @ApiModelProperty(value = "轮播图跳转URL")
    private String targetUrl;
    @ApiModelProperty(value = "轮播图显示顺序")
    private Integer displayOrder;
    @ApiModelProperty(value = "轮播图是否启用")
    private Boolean isActive;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC+8")
    private Date createdAt;
    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC+8")
    private Date updatedAt;
}
