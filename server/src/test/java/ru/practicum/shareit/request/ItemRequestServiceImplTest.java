package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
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
class ItemRequestServiceImplTest {

    @Mock
    private ItemRequestRepository itemRequestRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemRequestServiceImpl itemRequestService;

    private User user(Long id) {
        User u = new User();
        u.setId(id);
        u.setName("User " + id);
        u.setEmail("u" + id + "@mail.com");
        return u;
    }

    @Test
    void create_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemRequestService.create(1L, new ItemRequestCreateDto()));
    }

    @Test
    void create_shouldSave() {
        User requester = user(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(itemRequestRepository.save(any(ItemRequest.class))).thenAnswer(inv -> {
            ItemRequest r = inv.getArgument(0);
            r.setId(5L);
            return r;
        });

        ItemRequestCreateDto dto = new ItemRequestCreateDto();
        dto.setDescription("Need a drill");
        ItemRequestDto result = itemRequestService.create(1L, dto);

        assertEquals(5L, result.getId());
        assertEquals("Need a drill", result.getDescription());
    }

    @Test
    void findAllByUser_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemRequestService.findAllByUser(1L));
    }

    @Test
    void findAllByUser_shouldReturnEmpty() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRequestRepository.findAllByRequesterIdOrderByCreatedDesc(1L)).thenReturn(List.of());
        assertTrue(itemRequestService.findAllByUser(1L).isEmpty());
    }

    @Test
    void findAllByUser_shouldReturnRequestWithoutItems() {
        User requester = user(1L);
        ItemRequest req = new ItemRequest();
        req.setId(10L);
        req.setDescription("Need");
        req.setRequester(requester);
        req.setCreated(LocalDateTime.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(itemRequestRepository.findAllByRequesterIdOrderByCreatedDesc(1L)).thenReturn(List.of(req));
        when(itemRepository.findAllByRequestIdIn(List.of(10L))).thenReturn(List.of());

        List<ItemRequestDto> result = itemRequestService.findAllByUser(1L);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getItems().isEmpty());
    }

    @Test
    void findAllByUser_shouldReturnWithItems() {
        User requester = user(1L);
        User owner = user(2L);
        ItemRequest req = new ItemRequest();
        req.setId(10L);
        req.setDescription("Need");
        req.setRequester(requester);
        req.setCreated(LocalDateTime.now());

        Item item = new Item();
        item.setId(5L);
        item.setName("Drill");
        item.setOwner(owner);
        item.setRequestId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(itemRequestRepository.findAllByRequesterIdOrderByCreatedDesc(1L)).thenReturn(List.of(req));
        when(itemRepository.findAllByRequestIdIn(List.of(10L))).thenReturn(List.of(item));

        List<ItemRequestDto> result = itemRequestService.findAllByUser(1L);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
    }

    @Test
    void findAllOtherUsers_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemRequestService.findAllOtherUsers(1L, 0, 10));
    }

    @Test
    void findAllOtherUsers_shouldHandlePagination() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRequestRepository.findAllByRequesterIdNotOrderByCreatedDesc(eq(1L), any()))
                .thenReturn(List.of());

        assertTrue(itemRequestService.findAllOtherUsers(1L, 0, 10).isEmpty());
        assertTrue(itemRequestService.findAllOtherUsers(1L, 10, 10).isEmpty());
    }

    @Test
    void findById_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemRequestService.findById(1L, 5L));
    }

    @Test
    void findById_shouldThrow_whenRequestNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRequestRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemRequestService.findById(1L, 5L));
    }

    @Test
    void findById_shouldReturn() {
        User requester = user(1L);
        ItemRequest req = new ItemRequest();
        req.setId(5L);
        req.setDescription("Need");
        req.setRequester(requester);
        req.setCreated(LocalDateTime.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(itemRequestRepository.findById(5L)).thenReturn(Optional.of(req));
        when(itemRepository.findAllByRequestId(5L)).thenReturn(List.of());

        ItemRequestDto result = itemRequestService.findById(1L, 5L);
        assertEquals(5L, result.getId());
    }
}