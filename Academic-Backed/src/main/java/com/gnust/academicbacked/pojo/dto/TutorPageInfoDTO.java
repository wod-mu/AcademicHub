package com.gnust.academicbacked.pojo.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.gnust.academicbacked.handler.TeachingMethodSetTypeHandler;
import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@ApiModel(value = "家教分页查询DTO", description = "家教信息分页查询传输对象")
public class TutorPageInfoDTO {

    @ApiModelProperty(value = "当前页码", example = "1")
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    @ApiModelProperty(value = "每页记录数", example = "10")
    @NotNull(message = "每页记录数不能为空")
    @Min(value = 1, message = "每页记录数不能小于1")
    @Max(value = 100, message = "每页记录数不能大于100")
    private Integer pageSize = 10;

    @ApiModelProperty(value = "科目ID")
    private Integer subjectId;

    @ApiModelProperty(value = "科目名称")
    private String subjectName;

    @ApiModelProperty(value = "教师性别", notes = "0-不限 1-男 2-女")
    private Integer gender;

    @ApiModelProperty(value = "教师身份")
    private IdentityType identity;

    @ApiModelProperty(value = "教学方式")
    @TableField(typeHandler = TeachingMethodSetTypeHandler.class)
    private Set<TeachingMethod> teachingMethods;

    @ApiModelProperty(value = "排序方式", example = "smart", notes = "smart-智能排序 distance-距离最近 price_low-价格最低 price_high-价格最高")
    private String sortType = "smart";

    @ApiModelProperty(value = "用户当前位置经度")
    @Min(value = -180, message = "经度范围不合法")
    @Max(value = 180, message = "经度范围不合法")
    private Double currentLongitude;

    @ApiModelProperty(value = "用户当前位置纬度")
    @Min(value = -90, message = "纬度范围不合法")
    @Max(value = 90, message = "纬度范围不合法")
    private Double currentLatitude;

    @ApiModelProperty(value = "搜索关键词", notes = "昵称、简介等")
    private String keyword;

    @ApiModelProperty(value = "家教认证类型(0-身份证,1-身份证+学生证,2-身份证+学生证+教师资格证)")
    private Integer verifyStatus=0;

    /**
     * 获取偏移量，用于数据库分页查询
     */
    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }

    /**
     * 验证分页参数是否合法
     */
    public boolean validatePageParams() {
        return pageNum != null && pageNum > 0 && pageSize != null && pageSize > 0 && pageSize <= 100;
    }

    /**
     * 是否有位置信息
     */
    public boolean hasLocation() {
        return currentLongitude != null && currentLatitude != null;
    }

    /**
     * 是否按距离排序
     */
    public boolean isSortByDistance() {
        return "distance".equals(sortType);
    }

    /**
     * 是否按价格排序
     */
    public boolean isSortByPrice() {
        return "price_low".equals(sortType) || "price_high".equals(sortType);
    }

    /**
     * 是否智能排序
     */
    public boolean isSortBySmart() {
        return "smart".equals(sortType);
    }

    /**
     * 是否有科目筛选条件
     */
    public boolean hasSubjectFilter() {
        return subjectId != null && subjectId > 0;
    }

    /**
     * 是否有性别筛选条件
     */
    public boolean hasGenderFilter() {
        return gender != null;
    }

    /**
     * 是否有身份筛选条件
     */
    public boolean hasIdentityFilter() {
        return identity != null;
    }

    /**
     * 是否有教学方式筛选条件
     */
    public boolean hasTeachingMethodFilter() {
        return teachingMethods != null && !teachingMethods.isEmpty();
    }
}