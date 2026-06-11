package com.gnust.academicbacked.pojo.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "响应结果",description = "统一响应结果")
public class Result<T> {

    @ApiModelProperty(value = "状态码")
    private Integer code;

    @ApiModelProperty(value = "响应信息")
    private String message;

    @ApiModelProperty(value = "响应数据")
    private T data;

    @Schema(description = "状态码200,响应成功,返回数据")
    public static <T> Result<T> success(){
        return new Result<>(200,"响应成功",null);
    }

    @Schema(description = "状态码200,响应成功,返回数据")
    public static <T> Result<T> success(T data){
        return new Result<>(200,"响应成功",data);
    }

    @Schema(description = "状态码200,自定义响应消息,返回数据")
    public static <T> Result<T> success(String message,T data){
        return new Result<>(200,message,data);
    }

    @Schema(description = "状态码500,响应失败,返回错误信息")
    public static <T> Result<T> error(String message){
        return new Result<>(500,message,null);
    }

    @Schema(description = "自定义状态码,响应失败,返回错误信息")
    public static <T> Result<T> error(Integer code,String message){
        return new Result<>(code,message,null);
    }

    @Schema(description = "自定义状态码,响应失败,返回错误信息")
    public static <T> Result<T> error(Integer code,String message,T data){
        return new Result<>(code,message,data);
    }
}
