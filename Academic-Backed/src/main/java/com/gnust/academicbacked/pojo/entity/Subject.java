package com.gnust.academicbacked.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@ApiModel(value = "科目分类", description = "科目实体")
@TableName("subject")
public class Subject {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "科目ID")
    private Integer id;

    @ApiModelProperty(value = "科目名称")
    private String name;

    @ApiModelProperty(value = "父科目ID")
    private Integer parentId;

    @ApiModelProperty(value = "排序 越小越靠前")
    private Integer sortOrder = 0;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @ApiModelProperty(value = "子科目集合")
    private List<Subject> children = new ArrayList<>();

}
