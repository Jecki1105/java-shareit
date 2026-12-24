package ru.practicum.shareit.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private UserService userService;

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(userService.findAll()).thenReturn(List.of());
        mvc.perform(get("/users")).andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn200() throws Exception {
        when(userService.findById(1L)).thenReturn(new UserDto());
        mvc.perform(get("/users/1")).andExpect(status().isOk());
    }

    @Test
    void create_shouldReturn200() throws Exception {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        dto.setEmail("ivan@mail.com");
        when(userService.create(any(UserDto.class))).thenReturn(dto);

        mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        UserDto dto = new UserDto();
        dto.setName("Updated");
        when(userService.update(eq(1L), any(UserDto.class))).thenReturn(dto);

        mvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void delete_shouldReturn200() throws Exception {
        mvc.perform(delete("/users/1")).andExpect(status().isOk());
    }
}