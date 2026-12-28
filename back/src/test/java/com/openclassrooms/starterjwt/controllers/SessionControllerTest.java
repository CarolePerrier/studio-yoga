package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.services.SessionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SessionController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class SessionControllerTest {

    private static final String BASE_URL = "/api/session";

    private static final Long SESSION_ID = 1L;
    private static final Long TEACHER_ID = 2L;
    private static final Long USER_ID = 3L;
    private static final Long OTHER_USER_ID = 4L;
    private static final Long UNKNOWN_ID = 999L;

    @MockitoBean
    private SessionService sessionService;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private SessionDto sessionDto;
    private SessionDto savedSessionDto;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.clearContext();

        sessionDto = new SessionDto();
        sessionDto.setName("Morning Yoga");
        sessionDto.setDate(new Date());
        sessionDto.setTeacher_id(TEACHER_ID);
        sessionDto.setDescription("A relaxing yoga session");
        sessionDto.setUsers(List.of());

        savedSessionDto = new SessionDto();
        savedSessionDto.setId(SESSION_ID);
        savedSessionDto.setName(sessionDto.getName());
        savedSessionDto.setDate(sessionDto.getDate());
        savedSessionDto.setTeacher_id(TEACHER_ID);
        savedSessionDto.setDescription(sessionDto.getDescription());
        savedSessionDto.setUsers(List.of(USER_ID));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // =========================================================
    // GET ALL SESSIONS
    // =========================================================

    @Test
    void shouldReturnAllSessions() throws Exception {

        // Arrange
        when(sessionService.findAll())
                .thenReturn(List.of(savedSessionDto));

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(SESSION_ID))
                .andExpect(jsonPath("$[0].name").value("Morning Yoga"))
                .andExpect(jsonPath("$[0].teacher_id").value(TEACHER_ID))
                .andExpect(jsonPath("$[0].users[0]").value(USER_ID));

        verify(sessionService).findAll();
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnEmptyListWhenNoSessionExists() throws Exception {

        // Arrange
        when(sessionService.findAll())
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(sessionService).findAll();
        verifyNoMoreInteractions(sessionService);
    }

    // =========================================================
    // GET SESSION BY ID
    // =========================================================

    @Test
    void shouldReturnSessionById() throws Exception {

        // Arrange
        when(sessionService.getById(SESSION_ID))
                .thenReturn(savedSessionDto);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SESSION_ID))
                .andExpect(jsonPath("$.name").value("Morning Yoga"))
                .andExpect(jsonPath("$.teacher_id").value(TEACHER_ID))
                .andExpect(jsonPath("$.description")
                        .value("A relaxing yoga session"))
                .andExpect(jsonPath("$.date").exists())
                .andExpect(jsonPath("$.users[0]").value(USER_ID));

        verify(sessionService).getById(SESSION_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenSessionDoesNotExist()
            throws Exception {

        // Arrange
        when(sessionService.getById(UNKNOWN_ID))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", UNKNOWN_ID))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(sessionService).getById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidSessionId() throws Exception {

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // CREATE SESSION
    // =========================================================

    @Test
    void shouldCreateSession() throws Exception {

        // Arrange
        when(sessionService.create(any(SessionDto.class)))
                .thenReturn(savedSessionDto);

        // Act & Assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SESSION_ID))
                .andExpect(jsonPath("$.name").value("Morning Yoga"))
                .andExpect(jsonPath("$.teacher_id").value(TEACHER_ID));

        verify(sessionService).create(eq(sessionDto));
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenTeacherDoesNotExistOnCreate()
            throws Exception {

        // Arrange
        when(sessionService.create(any(SessionDto.class)))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isNotFound());

        verify(sessionService).create(eq(sessionDto));
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectNullSessionName() throws Exception {

        sessionDto.setName(null);

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectBlankSessionName() throws Exception {

        sessionDto.setName(" ");

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectSessionNameLongerThan50Characters()
            throws Exception {

        sessionDto.setName("a".repeat(51));

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectNullSessionDate() throws Exception {

        sessionDto.setDate(null);

        assertInvalidCreateRequest();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidTeacherId(Long teacherId) throws Exception {
        sessionDto.setTeacher_id(teacherId);
        assertInvalidCreateRequest();
    }


    @Test
    void shouldRejectNullDescription() throws Exception {

        sessionDto.setDescription(null);

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectBlankDescription() throws Exception {

        sessionDto.setDescription(" ");

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectDescriptionLongerThan2500Characters()
            throws Exception {

        sessionDto.setDescription("a".repeat(2501));

        assertInvalidCreateRequest();
    }

    @Test
    void shouldRejectMissingCreateRequestBody() throws Exception {

        // Act & Assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    @Test
    void shouldRejectMalformedCreateJson() throws Exception {

        // Act & Assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new byte[]{'{'}))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // UPDATE SESSION
    // =========================================================

    @Test
    void shouldUpdateSession() throws Exception {

        // Arrange
        sessionDto.setName("Updated Yoga");

        savedSessionDto.setName("Updated Yoga");

        when(sessionService.update(
                eq(SESSION_ID),
                any(SessionDto.class)))
                .thenReturn(savedSessionDto);

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SESSION_ID))
                .andExpect(jsonPath("$.name").value("Updated Yoga"))
                .andExpect(jsonPath("$.users[0]").value(USER_ID));

        verify(sessionService).update(SESSION_ID, sessionDto);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownSession()
            throws Exception {

        // Arrange
        when(sessionService.update(
                eq(UNKNOWN_ID),
                any(SessionDto.class)))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", UNKNOWN_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isNotFound());

        verify(sessionService).update(UNKNOWN_ID, sessionDto);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidUpdateRequest() throws Exception {

        // Arrange
        sessionDto.setName("");

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidIdOnUpdate() throws Exception {

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/invalid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    @Test
    void shouldRejectMalformedUpdateJson() throws Exception {

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", SESSION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new byte[]{'{'}))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // DELETE SESSION
    // =========================================================

    @Test
    void shouldDeleteSession() throws Exception {

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", SESSION_ID))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(sessionService).delete(SESSION_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownSession()
            throws Exception {

        // Arrange
        doThrow(new NotFoundException())
                .when(sessionService)
                .delete(UNKNOWN_ID);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", UNKNOWN_ID))
                .andExpect(status().isNotFound());

        verify(sessionService).delete(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidIdOnDelete() throws Exception {

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // PARTICIPATE
    // =========================================================

    @Test
    void shouldParticipateInSession() throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(sessionService)
                .participate(SESSION_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnBadRequestWhenUserAlreadyParticipates()
            throws Exception {

        // Arrange
        authenticateUser();

        doThrow(new BadRequestException())
                .when(sessionService)
                .participate(SESSION_ID, USER_ID, USER_ID);

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verify(sessionService)
                .participate(SESSION_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenParticipatingInUnknownSession()
            throws Exception {

        // Arrange
        authenticateUser();

        doThrow(new NotFoundException())
                .when(sessionService)
                .participate(UNKNOWN_ID, USER_ID, USER_ID);

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/{userId}",
                        UNKNOWN_ID, USER_ID))
                .andExpect(status().isNotFound());

        verify(sessionService)
                .participate(UNKNOWN_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldForwardAuthenticatedUserIdWhenParticipatingForAnotherUser()
            throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, OTHER_USER_ID))
                .andExpect(status().isOk());

        verify(sessionService)
                .participate(SESSION_ID, OTHER_USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldForwardNullPrincipalWhenParticipatingWithoutAuthentication()
            throws Exception {

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isOk());

        verify(sessionService)
                .participate(SESSION_ID, USER_ID, null);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidParticipantId() throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(post(
                        BASE_URL + "/{id}/participate/invalid",
                        SESSION_ID))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // NO LONGER PARTICIPATE
    // =========================================================

    @Test
    void shouldNoLongerParticipateInSession() throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(sessionService)
                .noLongerParticipate(SESSION_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnBadRequestWhenUserDoesNotParticipate()
            throws Exception {

        // Arrange
        authenticateUser();

        doThrow(new BadRequestException())
                .when(sessionService)
                .noLongerParticipate(SESSION_ID, USER_ID, USER_ID);

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isBadRequest());

        verify(sessionService)
                .noLongerParticipate(SESSION_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldReturnNotFoundWhenLeavingUnknownSession()
            throws Exception {

        // Arrange
        authenticateUser();

        doThrow(new NotFoundException())
                .when(sessionService)
                .noLongerParticipate(UNKNOWN_ID, USER_ID, USER_ID);

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/{userId}",
                        UNKNOWN_ID, USER_ID))
                .andExpect(status().isNotFound());

        verify(sessionService)
                .noLongerParticipate(UNKNOWN_ID, USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldForwardAuthenticatedUserIdWhenLeavingForAnotherUser()
            throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, OTHER_USER_ID))
                .andExpect(status().isOk());

        verify(sessionService)
                .noLongerParticipate(
                        SESSION_ID, OTHER_USER_ID, USER_ID);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldForwardNullPrincipalWhenLeavingWithoutAuthentication()
            throws Exception {

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isOk());

        verify(sessionService)
                .noLongerParticipate(SESSION_ID, USER_ID, null);
        verifyNoMoreInteractions(sessionService);
    }

    @Test
    void shouldRejectInvalidUserIdWhenLeavingSession()
            throws Exception {

        // Arrange
        authenticateUser();

        // Act & Assert
        mockMvc.perform(delete(
                        BASE_URL + "/{id}/participate/invalid",
                        SESSION_ID))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // UNSUPPORTED HTTP METHODS
    // =========================================================

    @Test
    void shouldRejectPatchMethod() throws Exception {

        // Act & Assert
        mockMvc.perform(patch(BASE_URL + "/{id}", SESSION_ID))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(sessionService);
    }

    @Test
    void shouldRejectGetMethodOnParticipationEndpoint()
            throws Exception {

        // Act & Assert
        mockMvc.perform(get(
                        BASE_URL + "/{id}/participate/{userId}",
                        SESSION_ID, USER_ID))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(sessionService);
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    private void assertInvalidCreateRequest() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(sessionService);
    }

    private void authenticateUser() {

        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(USER_ID)
                .username("user@example.com")
                .firstName("Test")
                .lastName("User")
                .password("encoded-password")
                .admin(false)
                .build();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }
}
