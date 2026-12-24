package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @Test
    void create_shouldCreateBooking() {
        User booker = new User();
        booker.setId(1L);

        User owner = new User();
        owner.setId(2L);

        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);
        item.setAvailable(true);

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });

        BookingDto result = bookingService.create(1L, dto);

        assertEquals(100L, result.getId());
        assertEquals(BookingStatus.WAITING, result.getStatus());
    }

    @Test
    void create_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);

        assertThrows(NotFoundException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenItemNotFound() {
        User booker = new User();
        booker.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);

        assertThrows(NotFoundException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenItemNotAvailable() {
        User booker = new User();
        booker.setId(1L);
        Item item = new Item();
        item.setOwner(new User());
        item.getOwner().setId(2L);
        item.setAvailable(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenOwnerBooksOwnItem() {
        User user = new User();
        user.setId(1L);
        Item item = new Item();
        item.setOwner(user);
        item.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);

        assertThrows(NotFoundException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenDatesInvalid() {
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        item.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);
        dto.setStart(null);
        dto.setEnd(null);

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void approve_shouldApproveBooking() {
        Booking booking = new Booking();
        booking.setId(1L);

        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);

        User booker = new User();
        booker.setId(3L);
        booker.setName("Booker");
        booker.setEmail("booker@mail.com");
        booking.setBooker(booker);

        booking.setStatus(BookingStatus.WAITING);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.approve(2L, 1L, true);

        assertEquals(BookingStatus.APPROVED, result.getStatus());
    }

    @Test
    void approve_shouldThrow_whenNotOwner() {
        Booking booking = new Booking();
        Item item = new Item();
        User owner = new User();
        owner.setId(2L);
        item.setOwner(owner);
        booking.setItem(item);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(ValidationException.class, () -> bookingService.approve(1L, 1L, true));
    }

    @Test
    void approve_shouldThrow_whenAlreadyProcessed() {
        Booking booking = new Booking();
        User owner = new User();
        owner.setId(1L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);
        booking.setStatus(BookingStatus.APPROVED);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(ValidationException.class, () -> bookingService.approve(1L, 1L, true));
    }

    @Test
    void findById_shouldReturnBooking_whenOwner() {
        Booking booking = new Booking();
        booking.setId(1L);
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);
        booking.setBooker(booker);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        BookingDto result = bookingService.findById(2L, 1L);
        assertNotNull(result);
    }

    @Test
    void findById_shouldThrow_whenNotOwnerAndNotBooker() {
        Booking booking = new Booking();
        booking.setId(1L);
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);
        booking.setBooker(booker);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(NotFoundException.class, () -> bookingService.findById(999L, 1L));
    }

    @Test
    void findAllByUser_shouldReturnAll() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookingRepository.findAllByBookerIdOrderByStartDesc(1L)).thenReturn(List.of());

        List<BookingDto> result = bookingService.findAllByUser(1L, "ALL");
        assertTrue(result.isEmpty());
    }

    @Test
    void findAllByUser_shouldHandleAllStates() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(bookingRepository.findAllByBookerIdAndStartBeforeAndEndAfterOrderByStartDesc(any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByBookerIdAndEndBeforeOrderByStartDesc(any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByBookerIdAndStartAfterOrderByStartDesc(any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByBookerIdAndStatusOrderByStartDesc(any(), any())).thenReturn(List.of());

        bookingService.findAllByUser(1L, "CURRENT");
        bookingService.findAllByUser(1L, "PAST");
        bookingService.findAllByUser(1L, "FUTURE");
        bookingService.findAllByUser(1L, "WAITING");
        bookingService.findAllByUser(1L, "REJECTED");
    }

    @Test
    void findAllByUser_shouldThrow_whenUnknownState() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class, () -> bookingService.findAllByUser(1L, "UNKNOWN"));
    }

    @Test
    void findAllByOwner_shouldReturnAllStates() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(bookingRepository.findAllByItemOwnerIdOrderByStartDesc(1L)).thenReturn(List.of());
        when(bookingRepository.findAllByItemOwnerIdAndStartBeforeAndEndAfterOrderByStartDesc(any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByItemOwnerIdAndEndBeforeOrderByStartDesc(any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByItemOwnerIdAndStartAfterOrderByStartDesc(any(), any())).thenReturn(List.of());
        when(bookingRepository.findAllByItemOwnerIdAndStatusOrderByStartDesc(any(), any())).thenReturn(List.of());

        bookingService.findAllByOwner(1L, "ALL");
        bookingService.findAllByOwner(1L, "CURRENT");
        bookingService.findAllByOwner(1L, "PAST");
        bookingService.findAllByOwner(1L, "FUTURE");
        bookingService.findAllByOwner(1L, "WAITING");
        bookingService.findAllByOwner(1L, "REJECTED");
    }

    @Test
    void create_shouldThrow_whenEndNotAfterStart() {
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        item.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);
        dto.setStart(LocalDateTime.now().plusDays(2));
        dto.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenStartInPast() {
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        item.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        BookItemRequestDto dto = new BookItemRequestDto();
        dto.setItemId(10L);
        dto.setStart(LocalDateTime.now().minusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void approve_shouldRejectBooking() {
        Booking booking = new Booking();
        booking.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);
        booking.setStatus(BookingStatus.WAITING);

        User booker = new User();
        booker.setId(3L);
        booker.setName("Booker");
        booker.setEmail("b@mail.com");
        booking.setBooker(booker);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.approve(2L, 1L, false);
        assertEquals(BookingStatus.REJECTED, result.getStatus());
    }

    @Test
    void approve_shouldThrow_whenBookingNotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.approve(1L, 1L, true));
    }

    @Test
    void findById_shouldReturnBooking_whenBooker() {
        Booking booking = new Booking();
        booking.setId(1L);
        User booker = new User();
        booker.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setOwner(owner);
        booking.setItem(item);
        booking.setBooker(booker);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        assertNotNull(bookingService.findById(1L, 1L));
    }

    @Test
    void findById_shouldThrow_whenBookingNotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.findById(1L, 1L));
    }

    @Test
    void findAllByUser_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.findAllByUser(1L, "ALL"));
    }

    @Test
    void findAllByOwner_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.findAllByOwner(1L, "ALL"));
    }
}
