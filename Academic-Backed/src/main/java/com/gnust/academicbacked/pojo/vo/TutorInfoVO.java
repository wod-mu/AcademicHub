package com.gnust.academicbacked.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@ApiModel(value = "教员信息VO", description = "教员信息视图对象")
public class TutorInfoVO {

    @ApiModelProperty(value = "发布ID")
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "出生年月")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthDate;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "身份")
    private IdentityType identity;

    @ApiModelProperty(value = "授课方式")
    private Set<TeachingMethod> teachingMethod;

    @ApiModelProperty(value = "教授科目ID列表")
    private List<Integer> subjectIds;

    @ApiModelProperty(value = "期望时薪")
    private Integer hourlyRate;

    @ApiModelProperty(value = "授课薪资备注")
    private String salaryRemark;

    @ApiModelProperty(value = "可授课时间描述")
    private String availableTime;

    @ApiModelProperty(value = "描述简介")
    private String description;

    @ApiModelProperty(value = "状态(1:审核中 2:有效 3:已关闭)")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}