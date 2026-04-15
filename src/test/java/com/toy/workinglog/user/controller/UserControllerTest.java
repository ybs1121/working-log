package com.toy.workinglog.user.controller;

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
class UserControllerTest {

    private static final String CREATE_ALICE_REQUEST = """
            {
              "name": "Alice",
              "email": "alice@example.com"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createUser() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_ALICE_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createUserWithDuplicateEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_ALICE_REQUEST))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_ALICE_REQUEST))
                .andExpect(status().isConflict());
    }

    @Test
    void getUser() throws Exception {
        Long userId = createUserAndReturnId(CREATE_ALICE_REQUEST);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void getAllUsers() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_ALICE_REQUEST))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob",
                                  "email": "bob@example.com"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[1].name").value("Bob"));
    }

    @Test
    void updateUser() throws Exception {
        Long userId = createUserAndReturnId(CREATE_ALICE_REQUEST);

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Kim",
                                  "email": "alice.kim@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Alice Kim"))
                .andExpect(jsonPath("$.email").value("alice.kim@example.com"));
    }

    @Test
    void updateUserWithDuplicateEmail() throws Exception {
        Long aliceId = createUserAndReturnId(CREATE_ALICE_REQUEST);

        createUserAndReturnId("""
                {
                  "name": "Bob",
                  "email": "bob@example.com"
                }
                """);

        mockMvc.perform(put("/api/users/{id}", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice",
                                  "email": "bob@example.com"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteUser() throws Exception {
        Long userId = createUserAndReturnId(CREATE_ALICE_REQUEST);

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUserWithWorkingLogs() throws Exception {
        Long userId = createUserAndReturnId(CREATE_ALICE_REQUEST);
        Long projectId = createProjectAndReturnId(userId);
        createWorkingLog(projectId, userId);

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId));
    }

    private Long createUserAndReturnId(String requestBody) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        String idValue = responseBody.replaceAll(".*\"id\":(\\d+).*", "$1");
        return Long.parseLong(idValue);
    }

    private Long createProjectAndReturnId(Long authorId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Working Log",
                                  "authorId": %d,
                                  "title": "Initial Setup",
                                  "content": "Project bootstrap",
                                  "status": "PLANNED"
                                }
                                """.formatted(authorId)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        String idValue = responseBody.replaceAll(".*\"id\":(\\d+).*", "$1");
        return Long.parseLong(idValue);
    }

    private void createWorkingLog(Long projectId, Long userId) throws Exception {
        mockMvc.perform(post("/api/workinglogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectId": %d,
                                  "userId": %d,
                                  "title": "Day 1",
                                  "content": "Created user delete safeguard",
                                  "workDate": "2026-04-15",
                                  "weekOfYear": 16
                                }
                                """.formatted(projectId, userId)))
                .andExpect(status().isCreated());
    }
}
