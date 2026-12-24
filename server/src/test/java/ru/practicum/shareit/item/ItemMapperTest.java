package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import static org.junit.jupiter.api.Assertions.*;

class ItemMapperTest {

    @Test
    void toItemDto_shouldMapAllFields() {
        User owner = new User();
        owner.setId(1L);
        Item item = new Item();
        item.setId(10L);
        item.setName("Drill");
        item.setDescription("Powerful");
        item.setAvailable(true);
        item.setRequestId(5L);
        item.setOwner(owner);

        ItemDto dto = ItemMapper.toItemDto(item);

        assertEquals(10L, dto.getId());
        assertEquals("Drill", dto.getName());
        assertEquals("Powerful", dto.getDescription());
        assertTrue(dto.getAvailable());
        assertEquals(5L, dto.getRequestId());
    }

    @Test
    void toItem_shouldMapAllFields() {
        User owner = new User();
        owner.setId(1L);
        ItemDto dto = new ItemDto();
        dto.setName("Drill");
        dto.setDescription("Powerful");
        dto.setAvailable(true);
        dto.setRequestId(5L);

        Item item = ItemMapper.toItem(dto, owner);

        assertEquals("Drill", item.getName());
        assertEquals("Powerful", item.getDescription());
        assertTrue(item.getAvailable());
        assertEquals(5L, item.getRequestId());
        assertEquals(owner, item.getOwner());
    }
}
