package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.exception.GlobalExceptionHandler;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final String BASE_URL = "/api/user";
    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@example.com";
    private static final String PASSWORD = "encoded-password";

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    private UserDto userDto;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
                )
                .build();

        userDto = new UserDto();
        userDto.setId(USER_ID);
        userDto.setEmail(EMAIL);
        userDto.setFirstName("Sophie");
        userDto.setLastName("Martin");
        userDto.setAdmin(false);
        userDto.setPassword(PASSWORD);

        authenticateUser();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ==================================================
    // GET USER
    // ==================================================

    @Test
    void shouldReturnUserById() throws Exception {
        // Arrange
        when(userService.getById(USER_ID, EMAIL))
                .thenReturn(userDto);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.firstName").value("Sophie"))
                .andExpect(jsonPath("$.lastName").value("Martin"))
                .andExpect(jsonPath("$.admin").value(false));

        verify(userService).getById(USER_ID, EMAIL);
    }

    @Test
    void shouldNotExposePasswordInResponse() throws Exception {
        // Arrange
        when(userService.getById(USER_ID, EMAIL))
                .thenReturn(userDto);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());

        verify(userService).getById(USER_ID, EMAIL);
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist()
            throws Exception {
        // Arrange
        when(userService.getById(999L, EMAIL))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(userService).getById(999L, EMAIL);
    }

    @Test
    void shouldReturnBadRequestWhenGetIdIsInvalid()
            throws Exception {
        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(userService);
    }

    // ==================================================
    // DELETE USER
    // ==================================================

    @Test
    void shouldDeleteUser() throws Exception {
        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(userService).delete(USER_ID, EMAIL);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownUser()
            throws Exception {
        // Arrange
        doThrow(new NotFoundException())
                .when(userService)
                .delete(999L, EMAIL);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(userService).delete(999L, EMAIL);
    }

    @Test
    void shouldReturnBadRequestWhenDeleteIdIsInvalid()
            throws Exception {
        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(userService);
    }

    // ==================================================
    // AUTHENTICATED PRINCIPAL
    // ==================================================

    @Test
    void shouldPassAuthenticatedUsernameToGetService()
            throws Exception {
        // Arrange
        String anotherEmail = "another@example.com";
        authenticateUser(anotherEmail);

        when(userService.getById(USER_ID, anotherEmail))
                .thenReturn(userDto);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isOk());

        verify(userService).getById(USER_ID, anotherEmail);
    }

    @Test
    void shouldPassAuthenticatedUsernameToDeleteService()
            throws Exception {
        // Arrange
        String anotherEmail = "another@example.com";
        authenticateUser(anotherEmail);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isOk());

        verify(userService).delete(USER_ID, anotherEmail);
    }

    @Test
    void shouldPassNullUsernameWhenGetHasNoPrincipal()
            throws Exception {
        // Arrange
        SecurityContextHolder.clearContext();

        when(userService.getById(USER_ID, null))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isNotFound());

        verify(userService).getById(USER_ID, null);
    }

    @Test
    void shouldPassNullUsernameWhenDeleteHasNoPrincipal()
            throws Exception {
        // Arrange
        SecurityContextHolder.clearContext();

        doThrow(new NotFoundException())
                .when(userService)
                .delete(USER_ID, null);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isNotFound());

        verify(userService).delete(USER_ID, null);
    }

    // ==================================================
    // UNSUPPORTED HTTP METHODS
    // ==================================================

    @Test
    void shouldRejectPostRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(post(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectPutRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", USER_ID))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(userService);
    }

    // ==================================================
    // TEST HELPERS
    // ==================================================

    private void authenticateUser() {
        authenticateUser(EMAIL);
    }

    private void authenticateUser(String email) {
        UserDetails principal = User.builder()
                .username(email)
                .password(PASSWORD)
                .roles("USER")
                .build();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }
}

