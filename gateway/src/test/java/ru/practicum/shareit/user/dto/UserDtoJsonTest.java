package ru.practicum.shareit.user.dto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class UserDtoJsonTest {

    @Autowired
    private JacksonTester<UserDto> json;

    @Test
    void testSerializeUserDto() throws Exception {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setName("Ivan Ludkov");
        dto.setEmail("ivan.ludkov@mail.com");

        var result = json.write(dto);

        assertThat(result).hasJsonPathNumberValue("$.id", 1);
        assertThat(result).hasJsonPathStringValue("$.name", "Ivan Ludkov");
        assertThat(result).hasJsonPathStringValue("$.email", "ivan.ludkov@mail.com");
    }

    @Test
    void testDeserializeUserDto() throws Exception {
        String content = "{\"id\":1,\"name\":\"Ivan Ludkov\",\"email\":\"ivan.ludkov@mail.com\"}";

        UserDto dto = json.parseObject(content);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Ivan Ludkov");
        assertThat(dto.getEmail()).isEqualTo("ivan.ludkov@mail.com");
    }
}