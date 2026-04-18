package com.toy.workinglog.common.controller;

import com.toy.workinglog.org.service.OrgService;
import com.toy.workinglog.project.service.ProjectService;
import com.toy.workinglog.user.service.UserService;
import com.toy.workinglog.worklog.service.WorkLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardPageController {

    private final OrgService orgService;
    private final UserService userService;
    private final ProjectService projectService;
    private final WorkLogService workLogService;

    @GetMapping({"/", "/ui"})
    public String dashboard(Model model) {
        model.addAttribute("orgCount", orgService.getOrgs().size());
        model.addAttribute("userCount", userService.getUsers().size());
        model.addAttribute("projectCount", projectService.getProjects().size());
        model.addAttribute("workLogCount", workLogService.getWorkLogs().size());
        return "ui/dashboard";
    }
}
