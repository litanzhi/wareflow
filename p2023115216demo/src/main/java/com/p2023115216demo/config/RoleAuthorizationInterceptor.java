package com.p2023115216demo.config;

import com.p2023115216demo.exception.PermissionDeniedException;
import com.p2023115216demo.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {

    private static final Set<String> VALID_ROLES = Set.of("admin", "manager", "user");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        if (HttpMethod.OPTIONS.matches(method) || isPublicPath(uri)) {
            return true;
        }

        String userId = request.getHeader("X-User-Id");
        String username = request.getHeader("X-Username");
        String role = request.getHeader("X-User-Role");

        if (isBlank(userId) || isBlank(username) || isBlank(role)) {
            throw new UnauthorizedException("请先登录");
        }
        if (!VALID_ROLES.contains(role)) {
            throw new UnauthorizedException("登录身份无效，请重新登录");
        }

        if (uri.startsWith("/api/user-warehouse/") || isRestrictedUserPath(uri)) {
            requireRole(role, "admin");
            return true;
        }

        if (uri.startsWith("/api/dashboard/")) {
            return true;
        }

        if (isBaseDataPath(uri) || isBusinessPath(uri)) {
            if ("user".equals(role) && !HttpMethod.GET.matches(method)) {
                throw new PermissionDeniedException("无权限执行该操作");
            }
            return true;
        }

        return true;
    }

    private boolean isPublicPath(String uri) {
        return uri.startsWith("/api/user/login")
                || uri.startsWith("/api/user/logout")
                || uri.startsWith("/api/user/current")
                || uri.startsWith("/api/user/register")
                || uri.startsWith("/swagger-ui")
                || uri.startsWith("/api-docs")
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/uploads/");
    }

    private boolean isRestrictedUserPath(String uri) {
        return uri.startsWith("/api/user/")
                && !uri.startsWith("/api/user/login")
                && !uri.startsWith("/api/user/logout")
                && !uri.startsWith("/api/user/current")
                && !uri.startsWith("/api/user/register");
    }

    private boolean isBaseDataPath(String uri) {
        return uri.startsWith("/api/warehouse/")
                || uri.startsWith("/api/storage-location/")
                || uri.startsWith("/api/shipper/")
                || uri.startsWith("/api/product-category/");
    }

    private boolean isBusinessPath(String uri) {
        return uri.startsWith("/api/product/")
                || uri.startsWith("/api/inbound-order/")
                || uri.startsWith("/api/outbound-order/")
                || uri.startsWith("/api/inventory-check/")
                || uri.startsWith("/api/inventory-record/")
                || uri.startsWith("/api/inventory-transaction/");
    }

    private void requireRole(String actualRole, String expectedRole) {
        if (!expectedRole.equals(actualRole)) {
            throw new PermissionDeniedException("无权限执行该操作");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
