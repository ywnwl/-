package com.hospital.hospitalmanagement.common;

public final class CurrentUser {
    private CurrentUser() {
    }

    public static Long userId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException("未登录");
        }
        String[] parts = authorization.substring("Bearer ".length()).split(":");
        if (parts.length < 1) {
            throw new BusinessException("登录状态无效");
        }
        try {
            return Long.parseLong(parts[0]);
        } catch (NumberFormatException exception) {
            throw new BusinessException("登录状态无效");
        }
    }
}
