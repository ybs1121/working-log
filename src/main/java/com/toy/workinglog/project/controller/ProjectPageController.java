package com.toy.workinglog.project.controller;

import com.toy.workinglog.org.service.OrgService;
import com.toy.workinglog.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui/projects")
@RequiredArgsConstructor
public class ProjectPageController {

    private final OrgService orgService;
    private final ProjectService projectService;

    @GetMapping
    public String projectsPage(Model model) {
        model.addAttribute("orgs", orgService.getOrgs());
        model.addAttribute("projects", projectService.getProjects());
        return "ui/projects";
    }
}
