package com.gnust.academicbacked.pojo.dto;

import com.gnust.academicbacked.pojo.enums.JumpType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "轮播图DTO", description = "轮播图数据传输对象")
public class CarouselDTO {
    @NotBlank(message = "标题不能为空")
    @ApiModelProperty(value = "标题", required = true)
    private String title;

    @ApiModelProperty(value = "图片URL")
    private String imageUrl;

    @NotBlank@NotNull(message = "图片文件不能为空")
    @ApiModelProperty(value = "图片文件")
    private MultipartFile imageFile;

    @NotNull(message = "跳转类型不能为空")
    @ApiModelProperty(value = "跳转类型", required = true)
    private Integer jumpType;

    @ApiModelProperty(value = "跳转URL")
    private String targetUrl;

    @NotNull(message = "排序权重不能为空")
    @ApiModelProperty(value = "排序权重", required = true)
    private Integer displayOrder;

    @NotNull(message = "启用状态不能为空")
    @ApiModelProperty(value = "启用状态", required = true)
    private Boolean isActive;

    // 获取跳转类型枚举
    public JumpType getJumpTypeEnum() {
        return JumpType.fromValue(jumpType);
    }

    // 设置跳转类型枚举
    public void setJumpTypeEnum(JumpType jumpType) {
        this.jumpType = jumpType.getValue();
    }
}
