package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.payload.response.JwtResponse;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;
import com.openclassrooms.starterjwt.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AuthControllerTest {

    private static final String LOGIN_URL = "/api/auth/login";
    private static final String REGISTER_URL = "/api/auth/register";

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@example.com";
    private static final String PASSWORD = "password123";
    private static final String FIRST_NAME = "Sophie";
    private static final String LAST_NAME = "Martin";
    private static final String TOKEN = "mock-jwt-token";

    private static final String SUCCESS_MESSAGE =
            "User registered successfully!";

    private static final String DUPLICATE_EMAIL_MESSAGE =
            "Error: Email is already taken!";

    private static final String MALFORMED_JSON = "{invalid-json";

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginRequest loginRequest;

    private SignupRequest signupRequest;

    @BeforeEach
    void setUp() {

        loginRequest = new LoginRequest();
        loginRequest.setEmail(EMAIL);
        loginRequest.setPassword(PASSWORD);

        signupRequest = new SignupRequest();
        signupRequest.setEmail(EMAIL);
        signupRequest.setPassword(PASSWORD);
        signupRequest.setFirstName(FIRST_NAME);
        signupRequest.setLastName(LAST_NAME);
    }

    // ==================================================
    // LOGIN - SUCCESS
    // ==================================================

    @Test
    void shouldAuthenticateUserSuccessfully() throws Exception {
        // Arrange
        JwtResponse jwtResponse = createJwtResponse(false);

        when(authService.authenticateUser(loginRequest))
                .thenReturn(jwtResponse);

        // Act & Assert
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value(TOKEN))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value(EMAIL))
                .andExpect(jsonPath("$.firstName").value(FIRST_NAME))
                .andExpect(jsonPath("$.lastName").value(LAST_NAME))
                .andExpect(jsonPath("$.admin").value(false));

        verify(authService).authenticateUser(loginRequest);
    }

    @Test
    void shouldAuthenticateAdminSuccessfully() throws Exception {
        // Arrange
        JwtResponse jwtResponse = createJwtResponse(true);

        when(authService.authenticateUser(loginRequest))
                .thenReturn(jwtResponse);

        // Act & Assert
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(TOKEN))
                .andExpect(jsonPath("$.admin").value(true));

        verify(authService).authenticateUser(loginRequest);
    }

    // ==================================================
    // LOGIN - VALIDATION
    // ==================================================

    @Test
    void shouldRejectLoginWithoutEmail() throws Exception {
        loginRequest.setEmail(null);

        assertInvalidLoginRequest();
    }

    @Test
    void shouldRejectLoginWithBlankEmail() throws Exception {
        loginRequest.setEmail("   ");

        assertInvalidLoginRequest();
    }

    @Test
    void shouldRejectLoginWithoutPassword() throws Exception {
        loginRequest.setPassword(null);

        assertInvalidLoginRequest();
    }

    @Test
    void shouldRejectLoginWithBlankPassword() throws Exception {
        loginRequest.setPassword("   ");

        assertInvalidLoginRequest();
    }

    @Test
    void shouldRejectMalformedLoginJson() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MALFORMED_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectLoginWithoutRequestBody() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    // ==================================================
    // REGISTER - SUCCESS
    // ==================================================

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {
        // Arrange
        MessageResponse messageResponse =
                new MessageResponse(SUCCESS_MESSAGE);

        when(authService.registerUser(signupRequest))
                .thenReturn(messageResponse);

        // Act & Assert
        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(SUCCESS_MESSAGE));

        verify(authService).registerUser(signupRequest);
    }

    // ==================================================
    // REGISTER - BUSINESS EXCEPTION
    // ==================================================

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists()
            throws Exception {

        // Arrange
        when(authService.registerUser(signupRequest))
                .thenThrow(new BadRequestException(
                        DUPLICATE_EMAIL_MESSAGE));

        // Act & Assert
        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(DUPLICATE_EMAIL_MESSAGE));

        verify(authService).registerUser(signupRequest);
    }

    // ==================================================
    // REGISTER - EMAIL VALIDATION
    // ==================================================

    @Test
    void shouldRejectRegistrationWithInvalidEmail()
            throws Exception {

        signupRequest.setEmail("invalid-email");

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooLongEmail()
            throws Exception {

        signupRequest.setEmail(
                "a".repeat(51) + "@example.com"
        );

        assertInvalidSignupRequest();
    }

    // ==================================================
    // REGISTER - FIRST NAME VALIDATION
    // ==================================================

    @Test
    void shouldRejectRegistrationWithoutFirstName()
            throws Exception {

        signupRequest.setFirstName(null);

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooShortFirstName()
            throws Exception {

        signupRequest.setFirstName("AB");

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooLongFirstName()
            throws Exception {

        signupRequest.setFirstName("A".repeat(21));

        assertInvalidSignupRequest();
    }

    // ==================================================
    // REGISTER - LAST NAME VALIDATION
    // ==================================================

    @Test
    void shouldRejectRegistrationWithoutLastName()
            throws Exception {

        signupRequest.setLastName(null);

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooShortLastName()
            throws Exception {

        signupRequest.setLastName("AB");

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooLongLastName()
            throws Exception {

        signupRequest.setLastName("A".repeat(21));

        assertInvalidSignupRequest();
    }

    // ==================================================
    // REGISTER - PASSWORD VALIDATION
    // ==================================================

    @Test
    void shouldRejectRegistrationWithoutPassword()
            throws Exception {

        signupRequest.setPassword(null);

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooShortPassword()
            throws Exception {

        signupRequest.setPassword("12345");

        assertInvalidSignupRequest();
    }

    @Test
    void shouldRejectRegistrationWithTooLongPassword()
            throws Exception {

        signupRequest.setPassword("a".repeat(41));

        assertInvalidSignupRequest();
    }

    // ==================================================
    // REGISTER - INVALID REQUEST BODY
    // ==================================================

    @Test
    void shouldRejectMalformedSignupJson() throws Exception {
        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MALFORMED_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectRegistrationWithoutRequestBody()
            throws Exception {

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    // ==================================================
    // UNSUPPORTED HTTP METHODS
    // ==================================================

    @Test
    void shouldRejectGetRequestOnLoginEndpoint()
            throws Exception {

        mockMvc.perform(get(LOGIN_URL))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectGetRequestOnRegisterEndpoint()
            throws Exception {

        mockMvc.perform(get(REGISTER_URL))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(authService);
    }

    // ==================================================
    // TEST HELPERS
    // ==================================================

    private JwtResponse createJwtResponse(boolean admin) {

        return new JwtResponse(
                TOKEN,
                USER_ID,
                EMAIL,
                FIRST_NAME,
                LAST_NAME,
                admin
        );
    }

    private void assertInvalidLoginRequest() throws Exception {

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    private void assertInvalidSignupRequest() throws Exception {

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }
}

