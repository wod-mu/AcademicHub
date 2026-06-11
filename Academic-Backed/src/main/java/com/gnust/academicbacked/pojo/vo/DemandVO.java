package com.gnust.academicbacked.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "家长需求VO", description = "家长需求视图对象")
public class DemandVO {

    @ApiModelProperty(value = "需求ID")
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "科目ID")
    private Integer subjectId;

    @ApiModelProperty(value = "科目名称")
    private String subjectName;

    @ApiModelProperty(value = "联系人姓名")
    private String name;

    @ApiModelProperty(value = "联系人电话")
    private String phone;

    @ApiModelProperty(value = "期望时薪")
    private Integer hourlyRate;

    @ApiModelProperty(value = "上门地址")
    private String address;

    @ApiModelProperty(value = "授课时间")
    private String teachingTime;

    @ApiModelProperty(value = "要求描述")
    private String requirements;

    @ApiModelProperty(value = "状态(1:待接单 2:已接单 3:已关闭)")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}