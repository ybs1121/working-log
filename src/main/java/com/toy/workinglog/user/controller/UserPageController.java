package com.toy.workinglog.user.controller;

import com.toy.workinglog.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui/users")
@RequiredArgsConstructor
public class UserPageController {

    private final UserService userService;

    @GetMapping
    public String usersPage(Model model) {
        model.addAttribute("users", userService.getUsers());
        return "ui/users";
    }
}
