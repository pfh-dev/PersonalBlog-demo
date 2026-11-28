package com.springboot.springboot3.anno;

import com.springboot.springboot3.validation.StateValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented //元注解
@Retention(RUNTIME) //标明注解的使用阶段，当前运行时阶段
@Target(FIELD)  //标明在哪生效，当前是属性上生效
@Constraint(validatedBy = { StateValidation.class })  //标明当前注解有哪个类定义校验规则
public @interface State {

    String message() default "state参数的值只能是已发布|草稿";    //校验失败后提供的信息

    Class<?>[] groups() default {}; //指定分组

    Class<? extends Payload>[] payload() default {};    //负载 获取State注解的附加信息
}
