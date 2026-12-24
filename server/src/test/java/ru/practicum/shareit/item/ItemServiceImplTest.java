package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentCreateDto;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private CommentRepository commentRepository;
    @Mock
    private ItemRequestRepository itemRequestRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private User makeUser(Long id) {
        User u = new User();
        u.setId(id);
        u.setName("User " + id);
        u.setEmail("u" + id + "@mail.com");
        return u;
    }

    @Test
    void findByOwner_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.findByOwner(1L));
    }

    @Test
    void findByOwner_shouldReturnEmpty_whenNoItems() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRepository.findAllByOwnerId(1L)).thenReturn(List.of());
        assertTrue(itemService.findByOwner(1L).isEmpty());
    }

    @Test
    void findByOwner_shouldEnrichWithCommentsAndBookings() {
        User owner = makeUser(1L);
        User booker = makeUser(2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);
        item.setName("Drill");
        item.setDescription("Desc");
        item.setAvailable(true);
        when(itemRepository.findAllByOwnerId(1L)).thenReturn(List.of(item));

        Comment comment = new Comment();
        comment.setId(1L);
        comment.setText("Good");
        comment.setAuthor(booker);
        comment.setItem(item);
        comment.setCreated(LocalDateTime.now());
        when(commentRepository.findAllByItemOwnerId(1L)).thenReturn(List.of(comment));

        LocalDateTime now = LocalDateTime.now();

        Booking past = new Booking();
        past.setId(1L);
        past.setItem(item);
        past.setBooker(booker);
        past.setStatus(BookingStatus.APPROVED);
        past.setStart(now.minusDays(5));
        past.setEnd(now.minusDays(4));

        Booking future = new Booking();
        future.setId(2L);
        future.setItem(item);
        future.setBooker(booker);
        future.setStatus(BookingStatus.APPROVED);
        future.setStart(now.plusDays(1));
        future.setEnd(now.plusDays(2));

        Booking waiting = new Booking();
        waiting.setId(3L);
        waiting.setItem(item);
        waiting.setBooker(booker);
        waiting.setStatus(BookingStatus.WAITING);
        waiting.setStart(now.plusDays(5));
        waiting.setEnd(now.plusDays(6));

        when(bookingRepository.findAllByItemOwnerIdOrderByStartDesc(1L))
                .thenReturn(List.of(past, future, waiting));

        List<ItemDto> result = itemService.findByOwner(1L);

        assertEquals(1, result.size());
        ItemDto dto = result.get(0);
        assertEquals(1, dto.getComments().size());
        assertEquals(1L, dto.getLastBooking().getId());
        assertEquals(2L, dto.getNextBooking().getId());
    }

    @Test
    void findById_shouldThrow_whenItemNotFound() {
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.findById(1L, 10L));
    }

    @Test
    void findById_shouldReturnItemWithBookingsForOwner() {
        User owner = makeUser(1L);
        User booker = makeUser(2L);
        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);

        Booking last = new Booking();
        last.setId(5L);
        last.setItem(item);
        last.setBooker(booker);

        Booking next = new Booking();
        next.setId(6L);
        next.setItem(item);
        next.setBooker(booker);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(10L)).thenReturn(List.of());
        when(bookingRepository.findLastBookingForItem(eq(10L), any())).thenReturn(List.of(last));
        when(bookingRepository.findNextBookingForItem(eq(10L), any())).thenReturn(List.of(next));

        ItemDto result = itemService.findById(1L, 10L);

        assertEquals(5L, result.getLastBooking().getId());
        assertEquals(6L, result.getNextBooking().getId());
    }

    @Test
    void findById_shouldReturnItemWithoutBookingsForOwner() {
        User owner = makeUser(1L);
        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(10L)).thenReturn(List.of());
        when(bookingRepository.findLastBookingForItem(eq(10L), any())).thenReturn(List.of());
        when(bookingRepository.findNextBookingForItem(eq(10L), any())).thenReturn(List.of());

        ItemDto result = itemService.findById(1L, 10L);

        assertNull(result.getLastBooking());
        assertNull(result.getNextBooking());
    }

    @Test
    void findById_shouldNotShowBookings_whenNotOwner() {
        User owner = makeUser(2L);
        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(10L)).thenReturn(List.of());

        ItemDto result = itemService.findById(1L, 10L);

        assertNull(result.getLastBooking());
        assertNull(result.getNextBooking());
    }

    @Test
    void create_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.create(1L, new ItemDto()));
    }

    @Test
    void create_shouldThrow_whenNameNull() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        ItemDto dto = new ItemDto();
        dto.setDescription("desc");
        dto.setAvailable(true);
        assertThrows(ValidationException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenNameBlank() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        ItemDto dto = new ItemDto();
        dto.setName("");
        dto.setDescription("desc");
        dto.setAvailable(true);
        assertThrows(ValidationException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenDescriptionNull() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        ItemDto dto = new ItemDto();
        dto.setName("name");
        dto.setAvailable(true);
        assertThrows(ValidationException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenDescriptionBlank() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        ItemDto dto = new ItemDto();
        dto.setName("name");
        dto.setDescription("");
        dto.setAvailable(true);
        assertThrows(ValidationException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenAvailableNull() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        ItemDto dto = new ItemDto();
        dto.setName("name");
        dto.setDescription("desc");
        dto.setAvailable(null);
        assertThrows(ValidationException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldThrow_whenRequestNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRequestRepository.findById(99L)).thenReturn(Optional.empty());
        ItemDto dto = new ItemDto();
        dto.setName("name");
        dto.setDescription("desc");
        dto.setAvailable(true);
        dto.setRequestId(99L);
        assertThrows(NotFoundException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void create_shouldSaveItem() {
        User owner = makeUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> {
            Item i = inv.getArgument(0);
            i.setId(10L);
            return i;
        });

        ItemDto dto = new ItemDto();
        dto.setName("name");
        dto.setDescription("desc");
        dto.setAvailable(true);

        ItemDto result = itemService.create(1L, dto);
        assertEquals(10L, result.getId());
    }

    @Test
    void update_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.update(1L, 10L, new ItemDto()));
    }

    @Test
    void update_shouldUpdatePartialFields() {
        User owner = makeUser(1L);
        Item existing = new Item();
        existing.setId(10L);
        existing.setOwner(owner);
        existing.setName("Old");
        existing.setDescription("Old desc");
        existing.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> inv.getArgument(0));

        ItemDto dto = new ItemDto();
        dto.setAvailable(false);
        ItemDto result = itemService.update(1L, 10L, dto);

        assertEquals("Old", result.getName());
        assertFalse(result.getAvailable());
    }

    @Test
    void update_shouldUpdateAllFields() {
        User owner = makeUser(1L);
        Item existing = new Item();
        existing.setId(10L);
        existing.setOwner(owner);
        existing.setName("Old");
        existing.setDescription("Old desc");
        existing.setAvailable(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> inv.getArgument(0));

        ItemDto dto = new ItemDto();
        dto.setName("New");
        dto.setDescription("New desc");
        dto.setAvailable(false);

        ItemDto result = itemService.update(1L, 10L, dto);
        assertEquals("New", result.getName());
        assertEquals("New desc", result.getDescription());
        assertFalse(result.getAvailable());
    }

    @Test
    void update_shouldThrow_whenNotOwner() {
        User owner = makeUser(2L);
        Item existing = new Item();
        existing.setId(10L);
        existing.setOwner(owner);

        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThrows(NotFoundException.class, () -> itemService.update(1L, 10L, new ItemDto()));
    }

    @Test
    void search_shouldReturnEmpty_whenBlank() {
        assertTrue(itemService.search(null).isEmpty());
        assertTrue(itemService.search("").isEmpty());
        assertTrue(itemService.search("   ").isEmpty());
    }

    @Test
    void search_shouldReturnItems() {
        when(itemRepository.search("drill")).thenReturn(List.of(new Item()));
        assertEquals(1, itemService.search("drill").size());
    }

    @Test
    void addComment_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.addComment(1L, 10L, new CommentCreateDto()));
    }

    @Test
    void addComment_shouldThrow_whenItemNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.addComment(1L, 10L, new CommentCreateDto()));
    }

    @Test
    void addComment_shouldThrow_whenTextBlank() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(new Item()));

        CommentCreateDto dto = new CommentCreateDto();
        dto.setText("");
        assertThrows(ValidationException.class, () -> itemService.addComment(1L, 10L, dto));
    }

    @Test
    void addComment_shouldThrow_whenNoBooking() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(makeUser(1L)));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(new Item()));
        when(bookingRepository.findAllByItemIdAndBookerIdAndStatusAndEndBefore(
                eq(10L), eq(1L), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(List.of());

        CommentCreateDto dto = new CommentCreateDto();
        dto.setText("Good");
        assertThrows(ValidationException.class, () -> itemService.addComment(1L, 10L, dto));
    }

    @Test
    void addComment_shouldSaveComment() {
        User author = makeUser(1L);
        Item item = new Item();
        item.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.findAllByItemIdAndBookerIdAndStatusAndEndBefore(
                eq(10L), eq(1L), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(List.of(new Booking()));
        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> {
            Comment c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });

        CommentCreateDto dto = new CommentCreateDto();
        dto.setText("Good");
        CommentDto result = itemService.addComment(1L, 10L, dto);

        assertEquals(100L, result.getId());
        assertEquals("User 1", result.getAuthorName());
    }
}