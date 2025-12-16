// src/test/java/com/example/todo/controller/TodoListControllerTest.java
package com.example.todo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TodoListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsEndpoint_WithoutAuth_RedirectsToLogin() throws Exception {
        mockMvc.perform(get("/lists"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login")); // ← ИСПРАВЛЕНО: убран http://localhost
    }
}