package ru.practicum.shareit.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorHandlerTest {

    private final ErrorHandler handler = new ErrorHandler();

    @Test
    void handleValidation_shouldReturnErrorResponse() {
        ErrorResponse resp = handler.handleValidation(new ValidationException("bad"));
        assertEquals("bad", resp.getError());
    }

    @Test
    void handleNotFound_shouldReturnErrorResponse() {
        ErrorResponse resp = handler.handleNotFound(new NotFoundException("nf"));
        assertEquals("nf", resp.getError());
    }

    @Test
    void handleConflict_shouldReturnErrorResponse() {
        ErrorResponse resp = handler.handleConflict(new ConflictException("cf"));
        assertEquals("cf", resp.getError());
    }

    @Test
    void handleAll_shouldReturnErrorResponse() {
        ErrorResponse resp = handler.handleAll(new RuntimeException("err"));
        assertEquals("err", resp.getError());
    }
}