package com.gnust.academicbacked.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gnust.academicbacked.pojo.enums.VerifyStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@TableName("teacher_verification")
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "教师认证信息", description = "教师认证信息实体")
public class TeacherVerification {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "真实姓名")
    private String realName;

    @ApiModelProperty(value = "身份证正面照片")
    private String idCardFront;

    @ApiModelProperty(value = "身份证背面照片")
    private String idCardBack;

    @ApiModelProperty(value = "学生证照片")
    private String studentCardPhoto;

    @ApiModelProperty(value = "教师资格证照片")
    private String teacherCertPhoto;

    @ApiModelProperty(value = "认证状态")
    private VerifyStatus verifyStatus;

    @ApiModelProperty(value = "审核不通过原因")
    private String rejectReason;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}
