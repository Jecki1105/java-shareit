package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void toUserDto_shouldMap() {
        User user = new User();
        user.setId(1L);
        user.setName("Ivan");
        user.setEmail("ivan@mail.com");

        UserDto dto = UserMapper.toUserDto(user);

        assertEquals(1L, dto.getId());
        assertEquals("Ivan", dto.getName());
        assertEquals("ivan@mail.com", dto.getEmail());
    }

    @Test
    void toUser_shouldMap() {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setName("Ivan");
        dto.setEmail("ivan@mail.com");

        User user = UserMapper.toUser(dto);

        assertEquals(1L, user.getId());
        assertEquals("Ivan", user.getName());
        assertEquals("ivan@mail.com", user.getEmail());
    }
}