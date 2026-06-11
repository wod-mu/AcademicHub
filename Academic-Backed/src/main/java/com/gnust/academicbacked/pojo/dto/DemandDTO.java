package com.gnust.academicbacked.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
@ApiModel(value = "家长需求DTO", description = "家长需求数据传输对象")
public class DemandDTO {

    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 30, message = "联系人姓名长度不能超过30个字符")
    @ApiModelProperty(value = "联系人姓名", required = true)
    private String name;

    @Pattern(regexp = "^1[3-9]\\d{9}$|^$", message = "手机号格式不正确")
    @ApiModelProperty(value = "联系人电话")
    private String phone;

    @NotNull(message = "科目ID不能为空")
    @ApiModelProperty(value = "科目ID", required = true)
    private Integer subjectId;

    @NotNull(message = "期望时薪不能为空")
    @ApiModelProperty(value = "期望时薪(0-10000)", required = true)
    private Integer hourlyRate;

    @NotBlank(message = "上门地址不能为空")
    @Size(max = 255, message = "上门地址长度不能超过255个字符")
    @ApiModelProperty(value = "上门地址", required = true)
    private String address;

    @NotBlank(message = "授课时间不能为空")
    @Size(max = 100, message = "授课时间长度不能超过100个字符")
    @ApiModelProperty(value = "授课时间", required = true)
    private String teachingTime;

    @Size(max = 1000, message = "要求描述长度不能超过1000个字符")
    @ApiModelProperty(value = "要求描述")
    private String requirements;
}