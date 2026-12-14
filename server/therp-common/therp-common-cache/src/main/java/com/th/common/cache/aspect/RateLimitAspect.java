package com.th.common.cache.aspect;

import com.th.common.cache.annotation.RateLimit;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.http.HttpStatus;
import com.th.common.core.utils.CryptoUtil;
import com.th.common.core.utils.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * Redisson 限流切面：按注解声明的窗口与次数放行，Redis 不可用时放行。
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RateLimitAspect {
    private static final String CACHE_PREFIX = "therp:rate:";
    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();
    private static final ParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();
    private static final String UNKNOWN_KEY = "unknown";

    private final RedissonClient redissonClient;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String key = buildKey(joinPoint, rateLimit);
        try {
            RRateLimiter limiter = redissonClient.getRateLimiter(key);
            limiter.trySetRate(RateType.OVERALL, rateLimit.permits(), rateLimit.interval(), RateIntervalUnit.SECONDS);
            if (!limiter.tryAcquire()) {
                throw new ServiceException(HttpStatus.TOO_MANY_REQUESTS, rateLimit.message());
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            // 限流组件故障不能阻断业务，记录后放行
            log.warn("Rate limit unavailable, request passed: key={}", key, e);
        }
        return joinPoint.proceed();
    }

    private String buildKey(ProceedingJoinPoint joinPoint, RateLimit rateLimit) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        String raw = evaluate(rateLimit.key(), method, joinPoint.getArgs());
        if (StrUtil.isBlank(raw)) {
            raw = clientIp();
        }
        String logical = method.getDeclaringClass().getSimpleName() + "." + method.getName()
                + ":" + rateLimit.permits() + ":" + rateLimit.interval() + ":" + StrUtil.toStr(raw);
        return CACHE_PREFIX + CryptoUtil.sha256Hex(logical);
    }

    private String clientIp() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return UNKNOWN_KEY;
        }
        HttpServletRequest request = servletAttributes.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StrUtil.isNotBlank(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String remote = request.getRemoteAddr();
        return StrUtil.isBlank(remote) ? UNKNOWN_KEY : remote;
    }

    private String evaluate(String expression, Method method, Object[] args) {
        if (StrUtil.isBlank(expression)) {
            return null;
        }
        try {
            StandardEvaluationContext context = new StandardEvaluationContext();
            if (args.length == 1) {
                context.setVariable("body", args[0]);
                context.setVariable("dto", args[0]);
            }
            context.setVariable("args", args);
            for (int i = 0; i < args.length; i++) {
                context.setVariable("p" + i, args[i]);
                context.setVariable("a" + i, args[i]);
            }
            String[] names = PARAMETER_NAME_DISCOVERER.getParameterNames(method);
            if (names != null) {
                for (int i = 0; i < names.length && i < args.length; i++) {
                    context.setVariable(names[i], args[i]);
                }
            }
            Object value = EXPRESSION_PARSER.parseExpression(expression).getValue(context);
            return value == null ? null : String.valueOf(value);
        } catch (Exception e) {
            log.warn("rate limit key expression evaluate failed: expression={}", expression, e);
            return null;
        }
    }
}
