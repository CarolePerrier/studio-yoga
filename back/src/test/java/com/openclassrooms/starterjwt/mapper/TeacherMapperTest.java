package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.models.Teacher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeacherMapperTest {

    private final TeacherMapper teacherMapper =
            Mappers.getMapper(TeacherMapper.class);

    private static final LocalDateTime CREATED_AT =
            LocalDateTime.of(2026, 1, 10, 10, 0);

    private static final LocalDateTime UPDATED_AT =
            LocalDateTime.of(2026, 2, 15, 14, 30);

    private Teacher teacher;
    private TeacherDto teacherDto;

    @BeforeEach
    void setUp() {

        teacher = Teacher.builder()
                .id(1L)
                .firstName("Sophie")
                .lastName("Martin")
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        teacherDto = new TeacherDto();

        teacherDto.setId(1L);
        teacherDto.setFirstName("Sophie");
        teacherDto.setLastName("Martin");
        teacherDto.setCreatedAt(CREATED_AT);
        teacherDto.setUpdatedAt(UPDATED_AT);
    }

    // ==================================================
    // Entity to DTO
    // ==================================================

    @Test
    void shouldConvertTeacherToDto() {

        TeacherDto result = teacherMapper.toDto(teacher);

        assertTeacherDto(result, teacher);
    }

    @Test
    void shouldReturnNullWhenTeacherIsNull() {

        TeacherDto result =
                teacherMapper.toDto((Teacher) null);

        assertNull(result);
    }

    // ==================================================
    // DTO to Entity
    // ==================================================

    @Test
    void shouldConvertDtoToTeacher() {

        Teacher result = teacherMapper.toEntity(teacherDto);

        assertTeacher(result, teacherDto);
    }

    @Test
    void shouldReturnNullWhenTeacherDtoIsNull() {

        Teacher result =
                teacherMapper.toEntity((TeacherDto) null);

        assertNull(result);
    }

    // ==================================================
    // Entity list to DTO list
    // ==================================================

    @Test
    void shouldConvertTeacherListToDtoList() {

        Teacher secondTeacher = Teacher.builder()
                .id(2L)
                .firstName("Thomas")
                .lastName("Dupont")
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        List<TeacherDto> result = teacherMapper.toDto(
                List.of(teacher, secondTeacher)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertTeacherDto(result.get(0), teacher);
        assertTeacherDto(result.get(1), secondTeacher);
    }

    @Test
    void shouldReturnEmptyDtoListWhenTeacherListIsEmpty() {
        List<TeacherDto> result =
                teacherMapper.toDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenTeacherListIsNull() {

        List<TeacherDto> result =
                teacherMapper.toDto((List<Teacher>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInTeacherList() {

        List<TeacherDto> result = teacherMapper.toDto(
                Arrays.asList(teacher, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertTeacherDto(result.get(0), teacher);
        assertNull(result.get(1));
    }

    // ==================================================
    // DTO list to Entity list
    // ==================================================

    @Test
    void shouldConvertDtoListToTeacherList() {

        TeacherDto secondTeacherDto = new TeacherDto();

        secondTeacherDto.setId(2L);
        secondTeacherDto.setFirstName("Thomas");
        secondTeacherDto.setLastName("Dupont");
        secondTeacherDto.setCreatedAt(CREATED_AT);
        secondTeacherDto.setUpdatedAt(UPDATED_AT);

        List<Teacher> result = teacherMapper.toEntity(
                List.of(teacherDto, secondTeacherDto)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertTeacher(result.get(0), teacherDto);
        assertTeacher(result.get(1), secondTeacherDto);
    }

    @Test
    void shouldReturnEmptyEntityListWhenDtoListIsEmpty() {
        List<Teacher> result =
                teacherMapper.toEntity(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenDtoListIsNull() {

        List<Teacher> result =
                teacherMapper.toEntity((List<TeacherDto>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInDtoList() {

        List<Teacher> result = teacherMapper.toEntity(
                Arrays.asList(teacherDto, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertTeacher(result.get(0), teacherDto);
        assertNull(result.get(1));
    }

    // ==================================================
    // Assertion helpers
    // ==================================================

    private void assertTeacherDto(
            TeacherDto actual,
            Teacher expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getId(), actual.getId()),
                () -> assertEquals(
                        expected.getFirstName(), actual.getFirstName()),
                () -> assertEquals(
                        expected.getLastName(), actual.getLastName()),
                () -> assertEquals(
                        expected.getCreatedAt(), actual.getCreatedAt()),
                () -> assertEquals(
                        expected.getUpdatedAt(), actual.getUpdatedAt())
        );
    }

    private void assertTeacher(
            Teacher actual,
            TeacherDto expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getId(), actual.getId()),
                () -> assertEquals(
                        expected.getFirstName(), actual.getFirstName()),
                () -> assertEquals(
                        expected.getLastName(), actual.getLastName()),
                () -> assertEquals(
                        expected.getCreatedAt(), actual.getCreatedAt()),
                () -> assertEquals(
                        expected.getUpdatedAt(), actual.getUpdatedAt())
        );
    }
}
