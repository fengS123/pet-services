package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
@Api(tags = "全局异常处理器")
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获sql异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException  ex){
        String message = ex.getMessage();
        if (message.contains("Duplicate entry")) { // 数据库中已经存在相同的记录
            String[] split = message.split("'");
            String username = split[2];
            String msg=username + MessageConstant.ALREADY_EXISTS;
            return Result.error(msg);
        }
        return Result.error("未知异常");
    }

    @ExceptionHandler
    public Result exceptionHandler(Exception ex) {
        log.error("未知异常: ", ex);
        return Result.error("未知异常: " + ex.getMessage());
    }
}