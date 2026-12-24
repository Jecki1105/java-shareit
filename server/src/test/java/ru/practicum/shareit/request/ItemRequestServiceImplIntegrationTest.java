package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemRequestServiceImplIntegrationTest {

    @Autowired
    private ItemRequestService itemRequestService;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Test
    void create_shouldSaveRequest() {
        User requester = createUser("req1@mail.com");

        ItemRequestCreateDto dto = new ItemRequestCreateDto();
        dto.setDescription("Need a ladder");

        ItemRequestDto created = itemRequestService.create(requester.getId(), dto);

        assertNotNull(created.getId());
        assertEquals("Need a ladder", created.getDescription());
        assertNotNull(created.getCreated());
        assertTrue(created.getItems().isEmpty());
    }

    @Test
    void findAllByUser_shouldReturnRequestsWithItems() {
        User requester = createUser("req2@mail.com");
        User owner = createUser("owner2@mail.com");

        ItemRequest request = new ItemRequest();
        request.setDescription("Need a hammer");
        request.setRequester(requester);
        request.setCreated(LocalDateTime.now());
        request = itemRequestRepository.save(request);

        Item item = new Item();
        item.setName("Hammer");
        item.setDescription("Steel hammer");
        item.setAvailable(true);
        item.setOwner(owner);
        item.setRequestId(request.getId());
        itemRepository.save(item);

        List<ItemRequestDto> result = itemRequestService.findAllByUser(requester.getId());

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
        assertEquals("Hammer", result.get(0).getItems().get(0).getName());
        assertEquals(owner.getId(), result.get(0).getItems().get(0).getOwnerId());
    }

    @Test
    void findAllOtherUsers_shouldExcludeOwnRequests() {
        User user1 = createUser("other1@mail.com");
        User user2 = createUser("other2@mail.com");

        ItemRequest req1 = new ItemRequest();
        req1.setDescription("For user1");
        req1.setRequester(user1);
        req1.setCreated(LocalDateTime.now());
        itemRequestRepository.save(req1);

        ItemRequest req2 = new ItemRequest();
        req2.setDescription("For user2");
        req2.setRequester(user2);
        req2.setCreated(LocalDateTime.now());
        itemRequestRepository.save(req2);

        List<ItemRequestDto> result = itemRequestService.findAllOtherUsers(user1.getId(), 0, 10);

        assertEquals(1, result.size());
        assertEquals("For user2", result.get(0).getDescription());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        User user = createUser("req3@mail.com");
        assertThrows(NotFoundException.class, () -> itemRequestService.findById(user.getId(), 99999L));
    }

    private User createUser(String email) {
        User user = new User();
        user.setName("User " + email);
        user.setEmail(email);
        return userRepository.save(user);
    }
}