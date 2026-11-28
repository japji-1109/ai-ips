package com.aiips.controller;

import com.aiips.dto.UserDto;
import com.aiips.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_returnsCreatedUser() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(authController).build();

        UserDto saved = UserDto.builder()
                .uid("uid-1")
                .email("alice@example.com")
                .displayName("Alice")
                .role("CANDIDATE")
                .build();

        when(userService.registerUser("uid-1", "alice@example.com", "Alice")).thenReturn(saved);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uid\":\"uid-1\",\"email\":\"alice@example.com\",\"displayName\":\"Alice\"}"))
                .andExpect(status().is(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.uid").value("uid-1"))
                .andExpect(jsonPath("$.data.role").value("CANDIDATE"));
    }
}
