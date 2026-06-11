package com.gnust.academicbacked.pojo.dto;

import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@ApiModel(value = "家教信息保存DTO", description = "家教信息保存传输对象")
public class TutorInfoDTO {

    @ApiModelProperty(value = "发布ID", notes = "更新时传，新增时不传")
    private Long id;

    @ApiModelProperty(value = "出生年月", required = true)
    @NotNull(message = "出生年月不能为空")
    private Date birthDate;

    @ApiModelProperty(value = "详细地址", required = true)
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址长度不能超过255个字符")
    private String address;

    @ApiModelProperty(value = "身份", required = true)
    @NotNull(message = "身份不能为空")
    private IdentityType identity;

    @ApiModelProperty(value = "授课方式", required = true)
    @NotEmpty(message = "授课方式不能为空")
    private Set<TeachingMethod> teachingMethod;

    @ApiModelProperty(value = "教授科目ID列表", required = true)
    @NotEmpty(message = "教授科目不能为空")
    private List<Integer> subjectIds;

    @ApiModelProperty(value = "期望时薪", required = true)
    @NotNull(message = "期望时薪不能为空")
    @Min(value = 0, message = "期望时薪不能小于0")
    @Max(value = 10000, message = "期望时薪不能大于10000")
    private Integer hourlyRate;

    @ApiModelProperty(value = "授课薪资备注")
    @Size(max = 200, message = "薪资备注长度不能超过200个字符")
    private String salaryRemark;

    @ApiModelProperty(value = "可授课时间描述", required = true)
    @NotBlank(message = "可授课时间不能为空")
    @Size(max = 100, message = "可授课时间描述长度不能超过100个字符")
    private String availableTime;

    @ApiModelProperty(value = "描述简介")
    @Size(max = 1000, message = "描述简介长度不能超过1000个字符")
    private String description;
}