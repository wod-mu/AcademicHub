package com.gnust.academicbacked.pojo.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gnust.academicbacked.handler.JacksonTypeHandler;
import com.gnust.academicbacked.handler.TeachingMethodSetTypeHandler;
import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Set;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "家教分页信息VO", description = "家教分页信息视图对象")
public class TutorPageInfoVO {
    @ApiModelProperty(value = "家教ID")
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "身份")
    private IdentityType identity;

    @ApiModelProperty(value = "授课方式")
    @TableField(typeHandler = TeachingMethodSetTypeHandler.class)
    private Set<TeachingMethod> teachingMethod;

    @ApiModelProperty(value = "教授科目ID列表")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Integer> subjectIds;

    @ApiModelProperty(value = "教授科目名称列表")
    private List<String> subjectNames;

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

    @ApiModelProperty(value = "昵称")
    private String nickname;

    @ApiModelProperty(value = "用户头像")
    private String avatarUrl;

    @ApiModelProperty(value = "用户性别")
    private Integer gender;

    @ApiModelProperty(value = "家教认证类型(0-身份证,1-身份证+学生证,2-身份证+学生证+教师资格证)")
    private Integer verifyStatus;

    @ApiModelProperty(value = "与用户位置的距离")
    private String distance;
}
