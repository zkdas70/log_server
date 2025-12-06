package com.zkdas.log_server.web.controllers.admin;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;

final class AccessValidator {
    private AccessValidator() {
    }

    public static void admin(CustomUserDetails user) {
        if (!user.is_admin()) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public static void root(CustomUserDetails user) {
        if (!user.is_root()) {
            throw new AccessDeniedException("Access denied");
        }
    }
}
