package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.services.TeacherService;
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

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TeacherController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class TeacherControllerTest {

    private static final String BASE_URL = "/api/teacher";

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Autowired
    private MockMvc mockMvc;

    private TeacherDto firstTeacher;
    private TeacherDto secondTeacher;

    @BeforeEach
    void setUp() {
        firstTeacher = new TeacherDto();
        firstTeacher.setId(1L);
        firstTeacher.setFirstName("Sophie");
        firstTeacher.setLastName("Martin");

        secondTeacher = new TeacherDto();
        secondTeacher.setId(2L);
        secondTeacher.setFirstName("Julie");
        secondTeacher.setLastName("Dupont");
    }

    // ==================================================
    // GET ALL TEACHERS
    // ==================================================

    @Test
    void shouldReturnAllTeachers() throws Exception {
        // Arrange
        when(teacherService.findAll())
                .thenReturn(List.of(firstTeacher, secondTeacher));

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Sophie"))
                .andExpect(jsonPath("$[0].lastName").value("Martin"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].firstName").value("Julie"))
                .andExpect(jsonPath("$[1].lastName").value("Dupont"));

        verify(teacherService).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoTeachersExist() throws Exception {
        // Arrange
        when(teacherService.findAll())
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));

        verify(teacherService).findAll();
    }

    // ==================================================
    // GET TEACHER BY ID
    // ==================================================

    @Test
    void shouldReturnTeacherById() throws Exception {
        // Arrange
        when(teacherService.getById(1L))
                .thenReturn(firstTeacher);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Sophie"))
                .andExpect(jsonPath("$.lastName").value("Martin"));

        verify(teacherService).getById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenTeacherDoesNotExist()
            throws Exception {
        // Arrange
        when(teacherService.getById(999L))
                .thenThrow(new NotFoundException());

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(teacherService).getById(999L);
    }

    // ==================================================
    // INVALID PATH VARIABLES
    // ==================================================

    @Test
    void shouldReturnBadRequestWhenIdIsNotNumeric()
            throws Exception {
        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(teacherService);
    }

    @Test
    void shouldReturnBadRequestWhenIdExceedsLongRange()
            throws Exception {
        // Act & Assert
        mockMvc.perform(
                        get(BASE_URL + "/9223372036854775808"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(teacherService);
    }

    // ==================================================
    // UNSUPPORTED HTTP METHODS
    // ==================================================

    @Test
    void shouldRejectPostRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(post(BASE_URL))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(teacherService);
    }

    @Test
    void shouldRejectPutRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/1"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(teacherService);
    }

    @Test
    void shouldRejectDeleteRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(teacherService);
    }
}
