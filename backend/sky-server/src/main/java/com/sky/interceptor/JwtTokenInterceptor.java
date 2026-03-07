package com.sky.interceptor;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.exception.BaseException;
import com.sky.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT Token拦截器
 */
@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            // 当前拦截到的不是动态方法，直接放行
            return true;
        }

        // 1、从请求头中获取令牌
        String token = request.getHeader("Authorization");

        // 2、校验令牌
        if (token == null || !token.startsWith("Bearer ")) {
            log.error("请求头中Authorization为空或格式错误");
            throw new BaseException(MessageConstant.USER_NOT_LOGIN);
        }

        token = token.substring(7); // 去掉"Bearer "前缀

        try {
            log.info("jwt校验: {}", token);
            DecodedJWT decodedJWT = JwtUtil.verifyToken(token);
            Long userId = decodedJWT.getClaim("userId").asLong();
            log.info("当前用户id：{}", userId);
            BaseContext.setCurrentId(userId);
            // 3、通过，放行
            return true;
        } catch (Exception ex) {
            // 4、不通过，响应401状态码
            log.error("JWT校验失败: {}", ex.getMessage());
            throw new BaseException(MessageConstant.USER_NOT_LOGIN);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        BaseContext.removeCurrentId();
    }
}
