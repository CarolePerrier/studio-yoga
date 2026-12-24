package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper =
            Mappers.getMapper(UserMapper.class);

    private static final LocalDateTime CREATED_AT =
            LocalDateTime.of(2026, 1, 10, 10, 0);

    private static final LocalDateTime UPDATED_AT =
            LocalDateTime.of(2026, 2, 15, 14, 30);

    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {

        user = User.builder()
                .id(1L)
                .email("user@example.com")
                .firstName("Carole")
                .lastName("Test")
                .password("encoded-password")
                .admin(false)
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        userDto = new UserDto();

        userDto.setId(1L);
        userDto.setEmail("user@example.com");
        userDto.setFirstName("Carole");
        userDto.setLastName("Test");
        userDto.setPassword("encoded-password");
        userDto.setAdmin(false);
        userDto.setCreatedAt(CREATED_AT);
        userDto.setUpdatedAt(UPDATED_AT);
    }

    // ==================================================
    // Entity to DTO
    // ==================================================

    @Test
    void shouldConvertUserToDto() {

        UserDto result = userMapper.toDto(user);

        assertUserDto(result, user);
    }

    @Test
    void shouldConvertAdminUserToDto() {

        user.setAdmin(true);

        UserDto result = userMapper.toDto(user);

        assertUserDto(result, user);
        assertTrue(result.isAdmin());
    }

    @Test
    void shouldReturnNullWhenUserIsNull() {

        UserDto result =
                userMapper.toDto((User) null);

        assertNull(result);
    }

    // ==================================================
    // DTO to Entity
    // ==================================================

    @Test
    void shouldConvertDtoToUser() {

        User result = userMapper.toEntity(userDto);

        assertUser(result, userDto);
    }

    @Test
    void shouldConvertAdminDtoToUser() {

        userDto.setAdmin(true);

        User result = userMapper.toEntity(userDto);

        assertUser(result, userDto);
        assertTrue(result.isAdmin());
    }

    @Test
    void shouldReturnNullWhenUserDtoIsNull() {

        User result =
                userMapper.toEntity((UserDto) null);

        assertNull(result);
    }

    // ==================================================
    // Entity list to DTO list
    // ==================================================

    @Test
    void shouldConvertUserListToDtoList() {

        User secondUser = User.builder()
                .id(2L)
                .email("admin@example.com")
                .firstName("Admin")
                .lastName("Test")
                .password("encoded-admin-password")
                .admin(true)
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        List<UserDto> result = userMapper.toDto(
                List.of(user, secondUser)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertUserDto(result.get(0), user);
        assertUserDto(result.get(1), secondUser);
    }

    @Test
    void shouldReturnEmptyDtoListWhenUserListIsEmpty() {

        List<UserDto> result =
                userMapper.toDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenUserListIsNull() {

        List<UserDto> result =
                userMapper.toDto((List<User>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInUserList() {

        List<UserDto> result = userMapper.toDto(
                Arrays.asList(user, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertUserDto(result.get(0), user);
        assertNull(result.get(1));
    }

    // ==================================================
    // DTO list to Entity list
    // ==================================================

    @Test
    void shouldConvertDtoListToUserList() {

        UserDto secondUserDto = new UserDto();

        secondUserDto.setId(2L);
        secondUserDto.setEmail("admin@example.com");
        secondUserDto.setFirstName("Admin");
        secondUserDto.setLastName("Test");
        secondUserDto.setPassword("encoded-admin-password");
        secondUserDto.setAdmin(true);
        secondUserDto.setCreatedAt(CREATED_AT);
        secondUserDto.setUpdatedAt(UPDATED_AT);

        List<User> result = userMapper.toEntity(
                List.of(userDto, secondUserDto)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertUser(result.get(0), userDto);
        assertUser(result.get(1), secondUserDto);
    }

    @Test
    void shouldReturnEmptyEntityListWhenDtoListIsEmpty() {

        List<User> result =
                userMapper.toEntity(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenDtoListIsNull() {

        List<User> result =
                userMapper.toEntity((List<UserDto>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInDtoList() {

        List<User> result = userMapper.toEntity(
                Arrays.asList(userDto, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertUser(result.get(0), userDto);
        assertNull(result.get(1));
    }

    // ==================================================
    // Assertion helpers
    // ==================================================

    private void assertUserDto(
            UserDto actual,
            User expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getId(), actual.getId()),
                () -> assertEquals(
                        expected.getEmail(), actual.getEmail()),
                () -> assertEquals(
                        expected.getFirstName(), actual.getFirstName()),
                () -> assertEquals(
                        expected.getLastName(), actual.getLastName()),
                () -> assertEquals(
                        expected.getPassword(), actual.getPassword()),
                () -> assertEquals(
                        expected.isAdmin(), actual.isAdmin()),
                () -> assertEquals(
                        expected.getCreatedAt(), actual.getCreatedAt()),
                () -> assertEquals(
                        expected.getUpdatedAt(), actual.getUpdatedAt())
        );
    }

    private void assertUser(
            User actual,
            UserDto expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getId(), actual.getId()),
                () -> assertEquals(
                        expected.getEmail(), actual.getEmail()),
                () -> assertEquals(
                        expected.getFirstName(), actual.getFirstName()),
                () -> assertEquals(
                        expected.getLastName(), actual.getLastName()),
                () -> assertEquals(
                        expected.getPassword(), actual.getPassword()),
                () -> assertEquals(
                        expected.isAdmin(), actual.isAdmin()),
                () -> assertEquals(
                        expected.getCreatedAt(), actual.getCreatedAt()),
                () -> assertEquals(
                        expected.getUpdatedAt(), actual.getUpdatedAt())
        );
    }
}
