package com.sky.annotaion;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
// @Target(ElementType.METHOD) 该注解只能用于方法上
@Target(ElementType.METHOD)
// @Retention(RetentionPolicy.RUNTIME) 该注解在运行时会被保留
@Retention(RetentionPolicy.RUNTIME)
// @interface 该注解是一个注解，用于定义注解
public @interface AoutFill {
    //数据库操作类型
    OperationType value();
}
