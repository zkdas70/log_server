package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.validators.limit_validator.limit_validator.ValidLimit;
import com.zkdas.log_server.web.exception.ResourceNotFoundException;
import com.zkdas.log_server.web.service.CustomUserDetailsService;
import com.zkdas.log_server.web.service.GroupService;
import com.zkdas.log_server.web.service.RoleCheckingService;
import jakarta.validation.constraints.Min;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;


@Validated
@Controller
@RequestMapping("/groups")
class GroupController {
    private final GroupService _GROUP_SERVICE;
    private final RoleCheckingService _ROLE_CHECKING_SERVICE;

    GroupController(GroupService group_service, CustomUserDetailsService user_service, RoleCheckingService roleCheckingService) {
        this._GROUP_SERVICE = group_service;

        this._ROLE_CHECKING_SERVICE = roleCheckingService;
    }


    @GetMapping("/my")
    public String get_user_groups(Model model, @AuthenticationPrincipal CustomUserDetails user,
                                  @ValidLimit @RequestParam(required = false, name = "limit", defaultValue = "100") int limit,
                                  @Min(0) @RequestParam(required = false, name = "offset", defaultValue = "0") long offset) {
        model.addAttribute("user_groups", this._GROUP_SERVICE.get_user_groups(user.user_entity().id(), limit, offset));
        return "user_groups";
    }

    @GetMapping("/{id}/members")
    public String view_group_members(@AuthenticationPrincipal CustomUserDetails user,
                                     @PathVariable("id") Long group_id, Model model,
                                     @ValidLimit @RequestParam(required = false, name = "limit", defaultValue = "100") int limit,
                                     @Min(0) @RequestParam(required = false, name = "offset", defaultValue = "0") long offset) {
        try {
            model.addAttribute("group", this._GROUP_SERVICE.get_by_id(group_id));
            model.addAttribute("members", this._GROUP_SERVICE.get_all_group_users(group_id, limit, offset));
            model.addAttribute("is_group_admin", this._ROLE_CHECKING_SERVICE.is_has_permission(group_id, user.user_entity().id(), PermissionType.ADMIN));
            return "group_members";

        } catch (NoSuchElementException e) {
            throw new ResourceNotFoundException();
        }
    }

    @GetMapping("/{id}/programs")
    public String view_group_programs(@AuthenticationPrincipal CustomUserDetails user,
                                      @PathVariable("id") long group_id, Model model,
                                      @ValidLimit @RequestParam(required = false, defaultValue = "100") int limit,
                                      @Min(0) @RequestParam(required = false, defaultValue = "0") long offset) {

        model.addAttribute("group", this._GROUP_SERVICE.get_by_id(group_id));
        model.addAttribute("programs", this._GROUP_SERVICE.get_all_group_programs(group_id, limit, offset));
        model.addAttribute("is_group_admin", this._ROLE_CHECKING_SERVICE.is_has_permission(group_id, user.user_entity().id(), PermissionType.ADMIN));

        return "group_programs";
    }

    @PostMapping("/leave")
    public String leave_group(@RequestParam("group_id") Long group_id, @AuthenticationPrincipal CustomUserDetails user) {
        this._GROUP_SERVICE.remove_user_from_group(group_id, user.user_entity().id());

        return "redirect:/groups";
    }

    @PostMapping("{id}/remove_user")
    public String remove_user_from_group(@AuthenticationPrincipal CustomUserDetails user,
                                         @RequestParam(name = "user_id") long user_id,
                                         @PathVariable("id") long group_id) {
        try {
            this._ROLE_CHECKING_SERVICE.validate_has_permission(group_id, user.user_entity().id(), PermissionType.ADMIN);

            this._GROUP_SERVICE.remove_user_from_group(group_id, user_id);

            return String.format("redirect:/groups/%d/members", group_id);
        } catch (Exception e) {
            throw new ResourceNotFoundException();
        }
    }
}