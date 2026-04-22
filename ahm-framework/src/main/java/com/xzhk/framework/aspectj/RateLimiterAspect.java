package com.xzhk.framework.aspectj;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.xzhk.common.annotation.RateLimiter;
import com.xzhk.common.enums.LimitType;
import com.xzhk.common.exception.ServiceException;
import com.xzhk.common.utils.StringUtils;
import com.xzhk.common.utils.ip.IpUtils;

/**
 * 限流处理（本地内存实现，单机部署专用）
 */
@Aspect
@Component
public class RateLimiterAspect
{
    private static final Logger log = LoggerFactory.getLogger(RateLimiterAspect.class);

    /** key -> [count, windowStartMs] */
    private final ConcurrentHashMap<String, long[]> counters = new ConcurrentHashMap<>();

    @Before("@annotation(rateLimiter)")
    public void doBefore(JoinPoint point, RateLimiter rateLimiter) throws Throwable
    {
        int time = rateLimiter.time();   // 时间窗口（秒）
        int count = rateLimiter.count(); // 允许次数

        String combineKey = getCombineKey(rateLimiter, point);
        long now = System.currentTimeMillis();
        long windowMs = time * 1000L;

        long[] slot = counters.compute(combineKey, (k, v) -> {
            if (v == null || (now - v[1]) >= windowMs) {
                return new long[]{ 1L, now };  // 新窗口
            }
            v[0]++;
            return v;
        });

        log.info("限制请求'{}',当前请求'{}',key'{}'", count, slot[0], combineKey);
        if (slot[0] > count)
        {
            throw new ServiceException("访问过于频繁，请稍候再试");
        }
    }

    public String getCombineKey(RateLimiter rateLimiter, JoinPoint point)
    {
        StringBuffer sb = new StringBuffer(rateLimiter.key());
        if (rateLimiter.limitType() == LimitType.IP)
        {
            sb.append(IpUtils.getIpAddr()).append("-");
        }
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        sb.append(method.getDeclaringClass().getName()).append("-").append(method.getName());
        return sb.toString();
    }
}
