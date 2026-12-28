package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private TeacherMapper teacherMapper;

    @InjectMocks
    private TeacherService teacherService;

    private Teacher teacher;
    private TeacherDto teacherDto;

    @BeforeEach
    void setUp() {
        teacher = new Teacher();
        teacher.setId(1L);
        teacher.setFirstName("Sophie");
        teacher.setLastName("Martin");

        teacherDto = new TeacherDto();
        teacherDto.setId(1L);
        teacherDto.setFirstName("Sophie");
        teacherDto.setLastName("Martin");
    }

    @Test
    void shouldReturnAllTeachers() {
        // Arrange
        List<Teacher> teachers = List.of(teacher);
        List<TeacherDto> teacherDtos = List.of(teacherDto);

        when(teacherRepository.findAll())
                .thenReturn(teachers);

        when(teacherMapper.toDto(teachers))
                .thenReturn(teacherDtos);

        // Act
        List<TeacherDto> result = teacherService.findAll();

        // Assert
        assertEquals(teacherDtos, result);

        verify(teacherRepository).findAll();
        verify(teacherMapper).toDto(teachers);

        verifyNoMoreInteractions(teacherRepository, teacherMapper);
    }

    @Test
    void shouldReturnEmptyListWhenNoTeachersExist() {
        // Arrange
        List<Teacher> teachers = List.of();

        when(teacherRepository.findAll())
                .thenReturn(teachers);

        when(teacherMapper.toDto(teachers))
                .thenReturn(List.of());

        // Act
        List<TeacherDto> result = teacherService.findAll();

        // Assert
        assertEquals(List.of(), result);

        verify(teacherRepository).findAll();
        verify(teacherMapper).toDto(teachers);

        verifyNoMoreInteractions(teacherRepository, teacherMapper);
    }

    @Test
    void shouldReturnTeacherDtoById() {
        // Arrange
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.of(teacher));

        when(teacherMapper.toDto(teacher))
                .thenReturn(teacherDto);

        // Act
        TeacherDto result = teacherService.getById(1L);

        // Assert
        assertEquals(teacherDto, result);

        verify(teacherRepository).findById(1L);
        verify(teacherMapper).toDto(teacher);

        verifyNoMoreInteractions(teacherRepository, teacherMapper);
    }

    @Test
    void shouldThrowExceptionWhenTeacherDtoNotFound() {
        // Arrange
        when(teacherRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> teacherService.getById(99L)
        );

        verify(teacherRepository).findById(99L);
        verifyNoInteractions(teacherMapper);

        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void shouldReturnTeacherEntityById() {
        // Arrange
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.of(teacher));

        // Act
        Teacher result = teacherService.findById(1L);

        // Assert
        assertEquals(teacher, result);

        verify(teacherRepository).findById(1L);
        verifyNoInteractions(teacherMapper);

        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void shouldThrowExceptionWhenTeacherEntityNotFound() {
        // Arrange
        when(teacherRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> teacherService.findById(99L)
        );

        verify(teacherRepository).findById(99L);
        verifyNoInteractions(teacherMapper);

        verifyNoMoreInteractions(teacherRepository);
    }
}
