package com.movie.common.utils;

import com.movie.common.constants.Constants;
import com.movie.common.security.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Security Utility Class
 */
public class SecurityUtils {

    private static JwtUtils jwtUtils;

    public static void setJwtUtils(JwtUtils jwtUtilsBean) {
        jwtUtils = jwtUtilsBean;
    }

    /**
     * Get current user ID from JWT token
     */
    public static Long getCurrentUserId() {
        HttpServletRequest request = getCurrentRequest();
        String token = getTokenFromRequest(request);
        if (StringUtils.hasText(token) && jwtUtils != null) {
            return jwtUtils.getUserIdFromToken(token);
        }
        return null;
    }

    /**
     * Get current username from JWT token
     */
    public static String getCurrentUsername() {
        HttpServletRequest request = getCurrentRequest();
        String token = getTokenFromRequest(request);
        if (StringUtils.hasText(token) && jwtUtils != null) {
            return jwtUtils.getUsernameFromToken(token);
        }
        return null;
    }

    /**
     * Get current user role from JWT token
     */
    public static String getCurrentUserRole() {
        HttpServletRequest request = getCurrentRequest();
        String token = getTokenFromRequest(request);
        if (StringUtils.hasText(token) && jwtUtils != null) {
            return jwtUtils.getRoleFromToken(token);
        }
        return null;
    }

    /**
     * Check if current user is admin
     */
    public static boolean isAdmin() {
        String role = getCurrentUserRole();
        return "ADMIN".equals(role);
    }

    /**
     * Get current HTTP request
     */
    private static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * Get JWT token from request
     */
    private static String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(Constants.TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(Constants.TOKEN_PREFIX)) {
            return bearerToken.substring(Constants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
