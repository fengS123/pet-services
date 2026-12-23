package com.sky.aspect;


import com.sky.annotaion.AoutFill;
import com.sky.context.BaseContext;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/*
* 自定义切面，用于公共字段的填充
* */
@Aspect
@Component
//Slf4j 日志注解
@Slf4j
public class AoutFillspect {

    // 定义切点，用于匹配所有Mapper接口的方法 annotation
    // execution(* com.sky.mapper.*.*(..)) 该表达式表示所有Mapper接口的方法
    // @annotation(com.sky.annotaion.AoutFill) 该表达式表示方法上有AoutFill注解
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotaion.AoutFill)")
    public void AoutFillspectCut() {

    }


    @Before("AoutFillspectCut()")
    public void aoutFill(JoinPoint joinPoint) {
        log.info("公共字段填充");
        // 从注解中获取数据库操作类型
        MethodSignature res = (MethodSignature) joinPoint.getSignature(); //方法签名对象
        AoutFill aoutFill = res.getMethod().getAnnotation(AoutFill.class);
        OperationType operationType = aoutFill.value(); // 从注解中获取数据库操作类型
        log.info("公共字段填充，返回值：{}", operationType);
        //获取数据库所有方法的参数
        Object[] objects = joinPoint.getArgs();
        log.info("数据库所有操作类型：{}", objects);
        if (objects == null || objects.length == 0) {
            return;
        }
        Object entity = objects[0];

        //准备赋值的数据
        LocalDateTime now = LocalDateTime.now();
        Long currentUser = BaseContext.getCurrentId();

        //根据不同的操作类型，为对应的属性通过反射赋值
        if (operationType == OperationType.INSERT) {
            // 插入操作
            // 为entity的createTime属性赋值为now
            try {
                // 获取方法对象
                Method setCreateTime= entity.getClass().getDeclaredMethod("setCreateTime",LocalDateTime.class);
                Method setUpdateTime=   entity.getClass().getDeclaredMethod("setUpdateTime",LocalDateTime.class);
                Method setCreateUser=  entity.getClass().getDeclaredMethod("setCreateUser",Long.class);
                Method setUspdateUser= entity.getClass().getDeclaredMethod("setUpdateUser",Long.class);
                // 调用方法，为属性赋值 invoke 方法 参数为对象实例和参数值
                setCreateTime.invoke(entity,now);
                setUpdateTime.invoke(entity,now);
                setCreateUser.invoke(entity,currentUser);
                setUspdateUser.invoke(entity,currentUser);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if (operationType == OperationType.UPDATE) {
            // 更新操作
            // 为entity的updateTime属性赋值为now
            try {
                // 获取方法对象
                Method setUpdateTime=   entity.getClass().getDeclaredMethod("setUpdateTime",LocalDateTime.class);
                Method setUspdateUser= entity.getClass().getDeclaredMethod("setUspdateUser",Long.class);
                // 调用方法，为属性赋值 invoke 方法 参数为对象实例和参数值
                setUpdateTime.invoke(entity,now);
                setUspdateUser.invoke(entity,currentUser);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
