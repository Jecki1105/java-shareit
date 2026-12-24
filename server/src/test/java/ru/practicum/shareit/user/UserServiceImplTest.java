package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findAll_shouldReturnList() {
        User user = new User();
        user.setId(1L);
        user.setName("Ivan");
        user.setEmail("ivan@mail.com");

        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDto> result = userService.findAll();

        assertEquals(1, result.size());
        assertEquals("Ivan", result.get(0).getName());
    }

    @Test
    void findById_shouldReturnUser() {
        User user = new User();
        user.setId(1L);
        user.setName("Ivan");
        user.setEmail("ivan@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.findById(1L));
    }

    @Test
    void create_shouldSaveUser() {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        dto.setEmail("ivan@mail.com");

        when(userRepository.findByEmail("ivan@mail.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserDto result = userService.create(dto);

        assertEquals(1L, result.getId());
        assertEquals("ivan@mail.com", result.getEmail());
    }

    @Test
    void create_shouldThrow_whenInvalidEmail() {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        dto.setEmail("invalid");

        assertThrows(ValidationException.class, () -> userService.create(dto));
    }

    @Test
    void create_shouldThrow_whenEmailConflict() {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        dto.setEmail("ivan@mail.com");

        User existing = new User();
        existing.setId(2L);
        when(userRepository.findByEmail("ivan@mail.com")).thenReturn(Optional.of(existing));

        assertThrows(ConflictException.class, () -> userService.create(dto));
    }

    @Test
    void update_shouldUpdateNameAndEmail() {
        User existing = new User();
        existing.setId(1L);
        existing.setName("Old");
        existing.setEmail("old@mail.com");

        UserDto dto = new UserDto();
        dto.setName("New");
        dto.setEmail("new@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("new@mail.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.update(1L, dto);

        assertEquals("New", result.getName());
        assertEquals("new@mail.com", result.getEmail());
    }

    @Test
    void update_shouldThrow_whenEmailConflictWithOtherUser() {
        User existing = new User();
        existing.setId(1L);
        existing.setEmail("old@mail.com");

        User other = new User();
        other.setId(2L);
        other.setEmail("taken@mail.com");

        UserDto dto = new UserDto();
        dto.setEmail("taken@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("taken@mail.com")).thenReturn(Optional.of(other));

        assertThrows(ConflictException.class, () -> userService.update(1L, dto));
    }

    @Test
    void delete_shouldDeleteUser() {
        User existing = new User();
        existing.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.delete(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.delete(1L));
    }

    @Test
    void create_shouldThrow_whenEmailNull() {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        assertThrows(ValidationException.class, () -> userService.create(dto));
    }

    @Test
    void create_shouldThrow_whenEmailBlank() {
        UserDto dto = new UserDto();
        dto.setName("Ivan");
        dto.setEmail("   ");
        assertThrows(ValidationException.class, () -> userService.create(dto));
    }

    @Test
    void update_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.update(1L, new UserDto()));
    }

    @Test
    void update_shouldUpdateOnlyName() {
        User existing = new User();
        existing.setId(1L);
        existing.setName("Old");
        existing.setEmail("old@mail.com");

        UserDto dto = new UserDto();
        dto.setName("New");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.update(1L, dto);
        assertEquals("New", result.getName());
        assertEquals("old@mail.com", result.getEmail());
    }

    @Test
    void update_shouldUpdateOnlyEmail() {
        User existing = new User();
        existing.setId(1L);
        existing.setName("Old");
        existing.setEmail("old@mail.com");

        UserDto dto = new UserDto();
        dto.setEmail("new@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("new@mail.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.update(1L, dto);
        assertEquals("Old", result.getName());
        assertEquals("new@mail.com", result.getEmail());
    }

    @Test
    void update_shouldAllowSameEmailForSameUser() {
        User existing = new User();
        existing.setId(1L);
        existing.setEmail("same@mail.com");

        UserDto dto = new UserDto();
        dto.setEmail("same@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("same@mail.com")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.update(1L, dto);
        assertEquals("same@mail.com", result.getEmail());
    }
}