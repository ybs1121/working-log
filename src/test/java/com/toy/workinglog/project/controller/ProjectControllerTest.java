package com.toy.workinglog.project.controller;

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
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createProject() throws Exception {
        Long authorId = createUserAndReturnId();

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectRequest(authorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Working Log"))
                .andExpect(jsonPath("$.authorId").value(authorId))
                .andExpect(jsonPath("$.title").value("Initial Setup"))
                .andExpect(jsonPath("$.content").value("Project bootstrap and user CRUD"))
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }

    @Test
    void createProjectWithUnknownAuthor() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectRequest(999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProject() throws Exception {
        Long authorId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(authorId);

        mockMvc.perform(get("/api/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.authorId").value(authorId))
                .andExpect(jsonPath("$.name").value("Working Log"))
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }

    @Test
    void getAllProjects() throws Exception {
        Long authorId = createUserAndReturnId();
        createProjectAndReturnId(authorId);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "API Server",
                                  "authorId": %d,
                                  "title": "Second Milestone",
                                  "content": "Project CRUD completed",
                                  "status": "IN_PROGRESS"
                                }
                                """.formatted(authorId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Working Log"))
                .andExpect(jsonPath("$[0].status").value("PLANNED"))
                .andExpect(jsonPath("$[1].name").value("API Server"))
                .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"));
    }

    @Test
    void updateProject() throws Exception {
        Long authorId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(authorId);

        mockMvc.perform(put("/api/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Working Log V2",
                                  "authorId": %d,
                                  "title": "Refined Scope",
                                  "content": "Added project CRUD",
                                  "status": "COMPLETED"
                                }
                                """.formatted(authorId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.name").value("Working Log V2"))
                .andExpect(jsonPath("$.title").value("Refined Scope"))
                .andExpect(jsonPath("$.content").value("Added project CRUD"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void deleteProject() throws Exception {
        Long authorId = createUserAndReturnId();
        Long projectId = createProjectAndReturnId(authorId);

        mockMvc.perform(delete("/api/projects/{id}", projectId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/projects/{id}", projectId))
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

    private Long createProjectAndReturnId(Long authorId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectRequest(authorId)))
                .andExpect(status().isCreated())
                .andReturn();

        return extractId(result);
    }

    private String createProjectRequest(Long authorId) {
        return """
                {
                  "name": "Working Log",
                  "authorId": %d,
                  "title": "Initial Setup",
                  "content": "Project bootstrap and user CRUD",
                  "status": "PLANNED"
                }
                """.formatted(authorId);
    }

    private Long extractId(MvcResult result) throws Exception {
        String responseBody = result.getResponse().getContentAsString();
        String idValue = responseBody.replaceAll(".*\"id\":(\\d+).*", "$1");
        return Long.parseLong(idValue);
    }
}
