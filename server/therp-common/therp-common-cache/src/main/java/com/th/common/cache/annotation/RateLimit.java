package com.th.common.cache.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 基于 Redisson 的接口限流注解。
 *
 * <p>按 key 在 interval 秒内最多放行 permits 次；key 为空时按方法 + 客户端 IP 限流。
 * Redis 不可用时放行，避免限流组件故障阻断业务。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface RateLimit {

    /**
     * 限流键 SpEL 表达式，如 {@code "#body.account"}；为空时按方法 + 客户端 IP。
     */
    String key() default "";

    /** 时间窗口内允许的请求数 */
    int permits() default 10;

    /** 时间窗口，单位秒 */
    int interval() default 60;

    /** 触发限流时的提示 */
    String message() default "请求过于频繁，请稍后再试";
}
