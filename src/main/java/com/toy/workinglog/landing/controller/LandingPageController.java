package com.toy.workinglog.landing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingPageController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/users/new")
    public String userForm() {
        return "user-form";
    }

    @GetMapping("/projects/new")
    public String projectForm() {
        return "project-form";
    }

    @GetMapping("/workinglogs/new")
    public String workingLogForm() {
        return "workinglog-form";
    }

    @GetMapping("/workinglogs")
    public String workingLogList() {
        return "workinglog-list";
    }
}
