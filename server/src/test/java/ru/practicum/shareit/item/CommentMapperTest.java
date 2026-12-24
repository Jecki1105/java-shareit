package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CommentMapperTest {

    @Test
    void toCommentDto_shouldMap() {
        Comment comment = new Comment();
        comment.setId(1L);
        comment.setText("Good");
        comment.setCreated(LocalDateTime.now());
        User author = new User();
        author.setName("Ivan");
        comment.setAuthor(author);

        CommentDto dto = CommentMapper.toCommentDto(comment);

        assertEquals(1L, dto.getId());
        assertEquals("Good", dto.getText());
        assertEquals("Ivan", dto.getAuthorName());
        assertNotNull(dto.getCreated());
    }
}