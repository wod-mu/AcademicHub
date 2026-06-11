package com.gnust.academicbacked.pojo.entity;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gnust.academicbacked.handler.JacksonTypeHandler;
import com.gnust.academicbacked.handler.TeachingMethodSetTypeHandler;
import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@ApiModel(value = "教员信息实体", description = "教员信息实体")
@TableName("teacher_subject")
public class TutorInfo {

    @TableId(value = "id", type = IdType.AUTO)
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
    @TableField(value = "teaching_method",typeHandler = TeachingMethodSetTypeHandler.class)
    private Set<TeachingMethod> teachingMethod;

    @ApiModelProperty(value = "教授科目ID列表")
    @TableField(value = "subject_ids",typeHandler = JacksonTypeHandler.class)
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