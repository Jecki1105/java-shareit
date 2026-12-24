package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.dto.CommentCreateDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private ItemService itemService;

    @Test
    void findByOwner_shouldReturn200() throws Exception {
        when(itemService.findByOwner(1L)).thenReturn(List.of());
        mvc.perform(get("/items").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn200() throws Exception {
        when(itemService.findById(1L, 10L)).thenReturn(new ItemDto());
        mvc.perform(get("/items/10").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void search_shouldReturn200() throws Exception {
        when(itemService.search("drill")).thenReturn(List.of());
        mvc.perform(get("/items/search").param("text", "drill"))
                .andExpect(status().isOk());
    }

    @Test
    void create_shouldReturn200() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setName("Drill");
        when(itemService.create(eq(1L), any(ItemDto.class))).thenReturn(dto);
        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        ItemDto dto = new ItemDto();
        when(itemService.update(eq(1L), eq(10L), any(ItemDto.class))).thenReturn(dto);
        mvc.perform(patch("/items/10")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void addComment_shouldReturn200() throws Exception {
        CommentCreateDto dto = new CommentCreateDto();
        dto.setText("Good");
        when(itemService.addComment(eq(1L), eq(10L), any(CommentCreateDto.class)))
                .thenReturn(null);
        mvc.perform(post("/items/10/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }
}