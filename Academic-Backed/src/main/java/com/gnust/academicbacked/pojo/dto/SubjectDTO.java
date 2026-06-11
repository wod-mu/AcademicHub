package com.gnust.academicbacked.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "科目DTO", description = "科目数据传输对象")
public class SubjectDTO {

    @NotBlank(message = "科目名称不能为空")
    @ApiModelProperty(value = "科目名称", required = true)
    private String name;

    @ApiModelProperty(value = "父级科目ID")
    private Integer parentId;

    @NotNull(message = "排序顺序不能为空")
    @ApiModelProperty(value = "排序顺序", required = true)
    private Integer sortOrder = 1;

}
