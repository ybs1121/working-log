package com.toy.workinglog.worklog.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WorkLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createWorkLog() throws Exception {
        Long userId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(userId);

        mockMvc.perform(post("/api/worklogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createWorkLogRequest(projectId, userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.projectId").value(projectId))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.title").value("Day 1"))
                .andExpect(jsonPath("$.content").value("Implemented user and project CRUD"))
                .andExpect(jsonPath("$.workDate").value("2026-04-15"))
                .andExpect(jsonPath("$.weekOfYear").value(16));
    }

    @Test
    void createWorkLogWithUnknownProject() throws Exception {
        Long userId = createUserAndReturnId();

        mockMvc.perform(post("/api/worklogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createWorkLogRequest(999L, userId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getWorkLog() throws Exception {
        Long userId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(userId);
        Long workLogId = createWorkLogAndReturnId(projectId, userId);

        mockMvc.perform(get("/api/worklogs/{id}", workLogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(workLogId))
                .andExpect(jsonPath("$.projectId").value(projectId))
                .andExpect(jsonPath("$.userId").value(userId));
    }

    @Test
    void getAllWorkLogs() throws Exception {
        Long userId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(userId);
        createWorkLogAndReturnId(projectId, userId);

        mockMvc.perform(post("/api/worklogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectId": %d,
                                  "userId": %d,
                                  "title": "Day 2",
                                  "content": "Implemented work log CRUD",
                                  "workDate": "2026-04-16",
                                  "weekOfYear": 16
                                }
                                """.formatted(projectId, userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/worklogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Day 1"))
                .andExpect(jsonPath("$[1].title").value("Day 2"));
    }

    @Test
    void updateWorkLog() throws Exception {
        Long userId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(userId);
        Long workLogId = createWorkLogAndReturnId(projectId, userId);

        mockMvc.perform(put("/api/worklogs/{id}", workLogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectId": %d,
                                  "userId": %d,
                                  "title": "Day 1 Revised",
                                  "content": "Added tests for work log CRUD",
                                  "workDate": "2026-04-15",
                                  "weekOfYear": 16
                                }
                                """.formatted(projectId, userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(workLogId))
                .andExpect(jsonPath("$.title").value("Day 1 Revised"))
                .andExpect(jsonPath("$.content").value("Added tests for work log CRUD"));
    }

    @Test
    void deleteWorkLog() throws Exception {
        Long userId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(userId);
        Long workLogId = createWorkLogAndReturnId(projectId, userId);

        mockMvc.perform(delete("/api/worklogs/{id}", workLogId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/worklogs/{id}", workLogId))
                .andExpect(status().isNotFound());
    }

    private Long createUserAndReturnId() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice",
                                  "email": "alice@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        return extractId(result);
    }

    private Long createProjectAndReturnId(Long userId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Working Log",
                                  "authorId": %d,
                                  "title": "Initial Setup",
                                  "content": "Project bootstrap and user CRUD"
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andReturn();

        return extractId(result);
    }

    private Long createWorkLogAndReturnId(Long projectId, Long userId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/worklogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createWorkLogRequest(projectId, userId)))
                .andExpect(status().isCreated())
                .andReturn();

        return extractId(result);
    }

    private String createWorkLogRequest(Long projectId, Long userId) {
        return """
                {
                  "projectId": %d,
                  "userId": %d,
                  "title": "Day 1",
                  "content": "Implemented user and project CRUD",
                  "workDate": "2026-04-15",
                  "weekOfYear": 16
                }
                """.formatted(projectId, userId);
    }

    private Long extractId(MvcResult result) throws Exception {
        String responseBody = result.getResponse().getContentAsString();
        String idValue = responseBody.replaceAll(".*\"id\":(\\d+).*", "$1");
        return Long.parseLong(idValue);
    }
}
