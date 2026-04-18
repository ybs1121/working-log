package com.toy.workinglog.org.controller;

import com.toy.workinglog.org.service.OrgService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui/orgs")
@RequiredArgsConstructor
public class OrgPageController {

    private final OrgService orgService;

    @GetMapping
    public String orgsPage(Model model) {
        model.addAttribute("orgs", orgService.getOrgs());
        return "ui/orgs";
    }
}
