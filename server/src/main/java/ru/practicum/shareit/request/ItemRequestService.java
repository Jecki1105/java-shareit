package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

public interface ItemRequestService {

    ItemRequestDto create(Long userId, ItemRequestCreateDto dto);

    List<ItemRequestDto> findAllByUser(Long userId);

    List<ItemRequestDto> findAllOtherUsers(Long userId, Integer from, Integer size);

    ItemRequestDto findById(Long userId, Long requestId);
}