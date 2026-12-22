package ru.practicum.shareit.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
    private UserClient userClient;

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(userClient.findAll()).thenReturn(ResponseEntity.ok(List.of()));
        mvc.perform(get("/users")).andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn200() throws Exception {
        when(userClient.findById(1L)).thenReturn(ResponseEntity.ok(new UserDto()));
        mvc.perform(get("/users/1")).andExpect(status().isOk());
    }

    @Test
    void create_shouldReturn200() throws Exception {
        UserDto dto = new UserDto();
        dto.setName("Ivan Ludkov");
        dto.setEmail("ivan.ludkov@mail.com");

        when(userClient.create(any(UserDto.class))).thenReturn(ResponseEntity.ok(dto));

        mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void create_shouldReturn400_whenInvalidEmail() throws Exception {
        UserDto dto = new UserDto();
        dto.setName("Ivan Ludkov");
        dto.setEmail("not-an-email");

        mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        UserDto dto = new UserDto();
        dto.setName("Updated");

        when(userClient.update(anyLong(), any(UserDto.class))).thenReturn(ResponseEntity.ok(dto));

        mvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void delete_shouldReturn200() throws Exception {
        when(userClient.delete(1L)).thenReturn(ResponseEntity.ok().build());
        mvc.perform(delete("/users/1")).andExpect(status().isOk());
    }
}
