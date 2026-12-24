package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemRequestMapperTest {

    @Test
    void toDto_shouldMapWithItems() {
        ItemRequest request = new ItemRequest();
        request.setId(1L);
        request.setDescription("Need a drill");
        request.setCreated(LocalDateTime.now());

        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setId(10L);
        item.setName("Drill");
        item.setOwner(owner);

        ItemRequestDto dto = ItemRequestMapper.toDto(request, List.of(item));

        assertEquals(1L, dto.getId());
        assertEquals("Need a drill", dto.getDescription());
        assertEquals(1, dto.getItems().size());
        assertEquals("Drill", dto.getItems().get(0).getName());
        assertEquals(2L, dto.getItems().get(0).getOwnerId());
    }

    @Test
    void toDto_shouldHandleNullItems() {
        ItemRequest request = new ItemRequest();
        request.setId(1L);
        ItemRequestDto dto = ItemRequestMapper.toDto(request, null);
        assertTrue(dto.getItems().isEmpty());
    }
}
