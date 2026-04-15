package com.toy.workinglog.landing.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LandingPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void renderLandingPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Working Log")))
                .andExpect(content().string(containsString("업무일지 보기")));
    }

    @Test
    void renderUserFormPage() throws Exception {
        mockMvc.perform(get("/users/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("User Registration")));
    }

    @Test
    void renderProjectFormPage() throws Exception {
        mockMvc.perform(get("/projects/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Project Registration")));
    }

    @Test
    void renderWorkingLogFormPage() throws Exception {
        mockMvc.perform(get("/workinglogs/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("WorkingLog Writing")));
    }

    @Test
    void renderWorkingLogListPage() throws Exception {
        mockMvc.perform(get("/workinglogs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("WorkingLog List")));
    }
}
