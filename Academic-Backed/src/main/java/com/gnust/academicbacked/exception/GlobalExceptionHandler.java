package com.gnust.academicbacked.exception;

import com.gnust.academicbacked.pojo.entity.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class GlobalExceptionHandler {

    //1xx（请求参数错误状态码）： 请求参数错误。
    public static final int PARAMS_ERROR = 100;

    //4xx（Java语法错误状态码）：需要后续操作才能完成这一请求。
    public static final int JAVA_ERROR = 400;

    //5xx（数据库请求错误状态码）：数据库服务器在处理请求的过程中发生了错误。
    public static final int DB_ERROR = 500;


    //请求参数错误
    @ExceptionHandler(ParamsException.class)
    @ResponseBody
    public Result<Object> handleParamsException(ParamsException e) {
        return Result.error(PARAMS_ERROR, e.getMessage());
    }

    //Java语法错误
    @ExceptionHandler(JavaException.class)
    @ResponseBody
    public Result<Object> handleJavaException(JavaException e) {
        return Result.error(JAVA_ERROR, e.getMessage());
    }

    //数据库异常
    @ExceptionHandler(DataBaseException.class)
    @ResponseBody
    public Result<Object> handleDataBaseException(DataBaseException e) {
        return Result.error(DB_ERROR, e.getMessage());
    }


    //异常 仅获取抛出异常的第一位置
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Object> handleException(Exception e) {
        return Result.error(300, e.getMessage(), e.getStackTrace()[0]);
    }

}
