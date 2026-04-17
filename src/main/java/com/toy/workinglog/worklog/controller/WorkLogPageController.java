package com.toy.workinglog.worklog.controller;

import com.toy.workinglog.project.service.ProjectService;
import com.toy.workinglog.user.service.UserService;
import com.toy.workinglog.worklog.service.WorkLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui/worklogs")
@RequiredArgsConstructor
public class WorkLogPageController {

    private final WorkLogService workLogService;
    private final UserService userService;
    private final ProjectService projectService;

    @GetMapping
    public String workLogsPage(Model model) {
        model.addAttribute("workLogs", workLogService.getWorkLogs());
        model.addAttribute("users", userService.getUsers());
        model.addAttribute("projects", projectService.getProjects());
        return "ui/worklogs";
    }
}
