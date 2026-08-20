package com.ngolik.authservice.controller;

import com.ngolik.authservice.dto.UserDTO;
import com.ngolik.authservice.service.UserService;
import com.ngolik.authservice.service.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void getUserByUsername_returns200AndBody_whenUserExists() throws Exception {
        UserDTO dto = new UserDTO();
        dto.setUsername("jdoe");
        dto.setEmail("jdoe@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");

        when(userService.getUserByUsername(eq("jdoe"))).thenReturn(dto);

        mockMvc.perform(get("/api/users/by-username/jdoe"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("jdoe"))
            .andExpect(jsonPath("$.email").value("jdoe@example.com"));
    }

    @Test
    void getUserByUsername_returns404_whenUserMissing() throws Exception {
        when(userService.getUserByUsername(eq("ghost")))
            .thenThrow(new ResourceNotFoundException("User not found with username ghost"));

        mockMvc.perform(get("/api/users/by-username/ghost"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("User not found with username ghost"));
    }

    @Test
    void getUserById_stillRoutesToIdHandler_notByUsernameHandler() throws Exception {
        UserDTO dto = new UserDTO();
        dto.setUsername("jdoe");

        when(userService.getUserById(eq(42L))).thenReturn(dto);

        mockMvc.perform(get("/api/users/42"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("jdoe"));
    }
}
