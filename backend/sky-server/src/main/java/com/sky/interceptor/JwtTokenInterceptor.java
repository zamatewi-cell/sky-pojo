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
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT token interceptor.
 */
@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    private static final String AUTHORIZATION_PREFIX = "Bearer ";
    private static final String ROLE_ADMIN = "admin";
    private static final String ROLE_MERCHANT = "merchant";
    private static final String ROLE_USER = "user";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token) || !token.startsWith(AUTHORIZATION_PREFIX)) {
            log.warn("Missing or malformed Authorization header");
            throw new BaseException(MessageConstant.USER_NOT_LOGIN);
        }

        try {
            DecodedJWT decodedJWT = JwtUtil.verifyToken(token.substring(AUTHORIZATION_PREFIX.length()));
            Long userId = decodedJWT.getClaim("userId").asLong();
            if (userId == null) {
                throw new BaseException(MessageConstant.USER_NOT_LOGIN);
            }

            String currentRole = resolveRole(decodedJWT);
            String requiredRole = resolveRequiredRole(request);
            if (requiredRole != null && !requiredRole.equals(currentRole)) {
                log.warn("Role mismatch, path={}, currentRole={}, requiredRole={}",
                        request.getRequestURI(), currentRole, requiredRole);
                throw new BaseException(MessageConstant.ACCESS_DENIED);
            }

            BaseContext.setCurrentId(userId);
            log.info("JWT authorized, path={}, userId={}, role={}", request.getRequestURI(), userId, currentRole);
            return true;
        } catch (BaseException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("JWT verification failed: {}", ex.getMessage());
            throw new BaseException(MessageConstant.USER_NOT_LOGIN);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.removeCurrentId();
    }

    private String resolveRequiredRole(HttpServletRequest request) {
        String path = StringUtils.hasText(request.getServletPath()) ? request.getServletPath() : request.getRequestURI();
        if (!StringUtils.hasText(path)) {
            return null;
        }
        if (path.startsWith("/admin/")) {
            return ROLE_ADMIN;
        }
        if (path.startsWith("/merchant/")) {
            return ROLE_MERCHANT;
        }
        if (path.startsWith("/user/")) {
            return ROLE_USER;
        }
        return null;
    }

    private String resolveRole(DecodedJWT decodedJWT) {
        String role = JwtUtil.getRole(decodedJWT);
        if (StringUtils.hasText(role)) {
            return role;
        }

        Long userId = decodedJWT.getClaim("userId").asLong();
        String username = decodedJWT.getClaim("username").asString();
        if (Long.valueOf(0L).equals(userId)) {
            return ROLE_ADMIN;
        }
        if (StringUtils.hasText(username) && username.startsWith("merchant:")) {
            return ROLE_MERCHANT;
        }
        return ROLE_USER;
    }
}
