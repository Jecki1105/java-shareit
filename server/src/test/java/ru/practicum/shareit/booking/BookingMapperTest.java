package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingShortDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperTest {

    @Test
    void toBookingDto_shouldMap() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStart(LocalDateTime.now());
        booking.setEnd(LocalDateTime.now().plusDays(1));
        booking.setStatus(BookingStatus.APPROVED);
        Item item = new Item();
        item.setId(5L);
        User booker = new User();
        booker.setId(7L);
        booking.setItem(item);
        booking.setBooker(booker);

        BookingDto dto = BookingMapper.toBookingDto(booking);

        assertEquals(1L, dto.getId());
        assertEquals(BookingStatus.APPROVED, dto.getStatus());
        assertEquals(5L, dto.getItem().getId());
        assertEquals(7L, dto.getBooker().getId());
    }

    @Test
    void toShortDto_shouldMap() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStart(LocalDateTime.now());
        booking.setEnd(LocalDateTime.now().plusDays(1));
        User booker = new User();
        booker.setId(7L);
        booking.setBooker(booker);

        BookingShortDto dto = BookingMapper.toShortDto(booking);

        assertEquals(1L, dto.getId());
        assertEquals(7L, dto.getBookerId());
    }

    @Test
    void toBooking_shouldMap() {
        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));
        Item item = new Item();
        User booker = new User();

        Booking booking = BookingMapper.toBooking(dto, item, booker);

        assertEquals(BookingStatus.WAITING, booking.getStatus());
        assertEquals(item, booking.getItem());
        assertEquals(booker, booking.getBooker());
    }
}