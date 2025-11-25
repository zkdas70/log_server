package com.zkdas.log_server.security;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@Aspect
@Component
public class RoleAspect {

    @Around("@annotation(require_role)")
    public Object check_role(ProceedingJoinPoint pjp, RequireRole require_role) throws Throwable {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        Parameter[] params = method.getParameters();

        CustomUserDetails user = _get_custom_user_details(pjp, params);

//        if (user.get_role(require_role.group_id()) < require_role.role()) {
//            throw
//        }


        return pjp.proceed();
    }

    private static CustomUserDetails _get_custom_user_details(ProceedingJoinPoint pjp, Parameter[] params) {
        Object[] args = pjp.getArgs();
        CustomUserDetails user = null;

        for (int i = 0; i < params.length; i++) {
            if (params[i].isAnnotationPresent(AuthenticationPrincipal.class) &&
                    params[i].getType().equals(CustomUserDetails.class)) {
                user = (CustomUserDetails) args[i];
                break;
            }
        }

        if (user == null) {
            throw new RuntimeException("CustomUserDetails parameter with @AuthenticationPrincipal not found");
        }
        return user;
    }
}
