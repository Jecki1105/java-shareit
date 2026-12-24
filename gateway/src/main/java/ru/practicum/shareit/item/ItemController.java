package ru.practicum.shareit.item;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.Constants;
import ru.practicum.shareit.item.dto.CommentCreateDto;
import ru.practicum.shareit.item.dto.ItemDto;

@RestController
@RequestMapping(path = "/items")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ItemController {

    private final ItemClient itemClient;

    @GetMapping
    public ResponseEntity<Object> findByOwner(@RequestHeader(Constants.USER_ID_HEADER) long userId) {
        log.info("Get items of user {}", userId);
        return itemClient.findByOwner(userId);
    }

    @GetMapping("/search")
    public ResponseEntity<Object> search(@RequestHeader(Constants.USER_ID_HEADER) long userId,
                                         @RequestParam String text) {
        log.info("Search items, userId={}, text={}", userId, text);
        return itemClient.search(userId, text);
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<Object> findById(@RequestHeader(Constants.USER_ID_HEADER) long userId,
                                           @PathVariable long itemId) {
        log.info("Get item {}, userId={}", itemId, userId);
        return itemClient.findById(userId, itemId);
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader(Constants.USER_ID_HEADER) long userId,
                                         @Valid @RequestBody ItemDto itemDto) {
        log.info("Create item {}, userId={}", itemDto, userId);
        return itemClient.create(userId, itemDto);
    }

    @PatchMapping("/{itemId}")
    public ResponseEntity<Object> update(@RequestHeader(Constants.USER_ID_HEADER) long userId,
                                         @PathVariable long itemId,
                                         @RequestBody ItemDto itemDto) {
        log.info("Update item {}, userId={}, {}", itemId, userId, itemDto);
        return itemClient.update(userId, itemId, itemDto);
    }

    @PostMapping("/{itemId}/comment")
    public ResponseEntity<Object> addComment(@RequestHeader(Constants.USER_ID_HEADER) long userId,
                                             @PathVariable long itemId,
                                             @Valid @RequestBody CommentCreateDto commentCreateDto) {
        log.info("Add comment to item {}, userId={}, {}", itemId, userId, commentCreateDto);
        return itemClient.addComment(userId, itemId, commentCreateDto);
    }
}