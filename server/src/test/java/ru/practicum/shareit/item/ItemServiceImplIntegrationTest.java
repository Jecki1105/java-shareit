package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemServiceImplIntegrationTest {

    @Autowired
    private ItemService itemService;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Test
    void create_shouldSaveItemWithRequestId() {
        User owner = new User();
        owner.setName("Owner");
        owner.setEmail("owner@example.com");
        owner = userRepository.save(owner);

        User requester = new User();
        requester.setName("Requester");
        requester.setEmail("requester@example.com");
        requester = userRepository.save(requester);

        ItemRequest request = new ItemRequest();
        request.setDescription("Need a drill");
        request.setRequester(requester);
        request.setCreated(LocalDateTime.now());
        request = itemRequestRepository.save(request);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Powerful drill");
        itemDto.setAvailable(true);
        itemDto.setRequestId(request.getId());

        ItemDto created = itemService.create(owner.getId(), itemDto);

        assertNotNull(created.getId());
        assertEquals("Drill", created.getName());
        assertEquals(request.getId(), created.getRequestId());

        Item saved = itemRepository.findById(created.getId()).orElseThrow();
        assertEquals(request.getId(), saved.getRequestId());
    }

    @Test
    void create_shouldThrow_whenRequestNotFound() {
        User owner = new User();
        owner.setName("Owner2");
        owner.setEmail("owner2@example.com");
        owner = userRepository.save(owner);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Powerful drill");
        itemDto.setAvailable(true);
        itemDto.setRequestId(99999L);

        final Long ownerId = owner.getId();
        assertThrows(NotFoundException.class, () -> itemService.create(ownerId, itemDto));
    }

    @Test
    void findByOwner_shouldReturnItemsOfUser() {
        User owner = new User();
        owner.setName("Owner3");
        owner.setEmail("owner3@example.com");
        owner = userRepository.save(owner);

        Item item = new Item();
        item.setName("Saw");
        item.setDescription("Sharp saw");
        item.setAvailable(true);
        item.setOwner(owner);
        itemRepository.save(item);

        List<ItemDto> items = itemService.findByOwner(owner.getId());

        assertEquals(1, items.size());
        assertEquals("Saw", items.get(0).getName());
    }
}