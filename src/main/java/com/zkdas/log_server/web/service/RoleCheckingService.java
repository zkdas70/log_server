package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.permission.PermissionType;
import jakarta.persistence.NoResultException;
import lombok.NonNull;
import org.springframework.stereotype.Service;

import java.rmi.AccessException;

@Service
public class RoleCheckingService {
    private final CustomUserDetailsService _USER_SERVICE;

    public RoleCheckingService(CustomUserDetailsService user_service) {
        this._USER_SERVICE = user_service;
    }

    public boolean is_has_permission(long group_id, long user_id, @NonNull PermissionType min_permission) {
        try {
            return this._USER_SERVICE.get_permission_type(group_id, user_id).ordinal() >= min_permission.ordinal();
        }  catch (NoResultException e) {
            return false;
        }
    }


    public void validate_has_permission(long group_id, long user_id, PermissionType min_permission) throws AccessException {
        if (!this.is_has_permission(group_id, user_id, min_permission)) {
            throw new AccessException("Access denied, permission is lower priority than minimum!");
        }
    }
}
