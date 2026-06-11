package com.gnust.academicbacked.pojo.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "科目VO", description = "科目视图对象")
public class SubjectVO {

    @ApiModelProperty(value = "科目ID")
    private Integer id;

    @ApiModelProperty(value = "科目名称")
    private String name;

    @ApiModelProperty(value = "排序顺序")
    private Integer sortOrder;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @ApiModelProperty(value = "子科目列表")
    private List<SubjectVO> children = new ArrayList<>();
}
