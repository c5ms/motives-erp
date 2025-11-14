package com.motiveschina.erp.application.service.aspects;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * show you how to use aop to strength the class
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ServiceAspect {

    @Before("execution(* com.motiveschina.erp.application.service.*Service+.*(..))")
    public void beforeAdvice(JoinPoint joinPoint) {
//        log.info("方法执行前: {}", joinPoint.getSignature());
    }

    @After("execution(* com.motiveschina.erp.application.service.*Service+.*(..))")
    public void afterAdvice(JoinPoint joinPoint) {
//        log.info("方法执行后: {}", joinPoint.getSignature());
    }
}
