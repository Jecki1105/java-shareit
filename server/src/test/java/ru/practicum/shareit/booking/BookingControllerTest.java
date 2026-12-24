package ru.practicum.shareit.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private BookingService bookingService;

    @Test
    void create_shouldReturn200() throws Exception {
        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));
        when(bookingService.create(eq(1L), any(BookItemRequestDto.class))).thenReturn(new BookingDto());

        mvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void approve_shouldReturn200() throws Exception {
        when(bookingService.approve(1L, 5L, true)).thenReturn(new BookingDto());
        mvc.perform(patch("/bookings/5")
                        .header("X-Sharer-User-Id", 1L)
                        .param("approved", "true"))
                .andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn200() throws Exception {
        when(bookingService.findById(1L, 5L)).thenReturn(new BookingDto());
        mvc.perform(get("/bookings/5").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void findAllByUser_shouldReturn200() throws Exception {
        when(bookingService.findAllByUser(1L, "ALL")).thenReturn(List.of());
        mvc.perform(get("/bookings").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void findAllByOwner_shouldReturn200() throws Exception {
        when(bookingService.findAllByOwner(1L, "ALL")).thenReturn(List.of());
        mvc.perform(get("/bookings/owner").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());
    }
}