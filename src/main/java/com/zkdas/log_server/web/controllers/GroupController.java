package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.web.exception.ResourceNotFoundException;
import com.zkdas.log_server.web.service.GroupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

import static com.zkdas.log_server.web.service.LimitOffsetValidator.validate_limit;

@Controller
@RequestMapping("/user-groups")
class GroupController {
    final GroupService _GROUP_SERVICE;

    GroupController(GroupService groupService) {
        this._GROUP_SERVICE = groupService;
    }


    @GetMapping
    public String get_user_groups(
            Model model,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") long offset) {
        validate_limit(limit);

        model.addAttribute("user_groups", this._GROUP_SERVICE.get_user_groups(user.user_entity().id(), limit, offset));
        return "user_groups";
    }

    @PostMapping("/leave")
    public String leave_group(@RequestParam("group_id") Long group_id, @AuthenticationPrincipal CustomUserDetails user) {
        this._GROUP_SERVICE.remove_user_from_group(group_id, user.user_entity().id());

        return "redirect:/user-groups";
    }

    @GetMapping("/{id}/members")
    public String view_group_members(@PathVariable("id") Long group_id, Model model,
                                     @RequestParam(required = false, defaultValue = "100") int limit,
                                     @RequestParam(required = false, defaultValue = "0") long offset) {
        validate_limit(limit);
        try {


            model.addAttribute("group", this._GROUP_SERVICE.get_by_id(group_id));
            model.addAttribute("members", this._GROUP_SERVICE.get_all_group_users(group_id, limit, offset));
            return "group_members";

        } catch (NoSuchElementException e) {
            throw new ResourceNotFoundException();
        }
    }
}