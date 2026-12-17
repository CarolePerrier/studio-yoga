package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.services.TeacherService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(
        componentModel = "spring",
        imports = {
                Collections.class,
                Optional.class,
                Collectors.class
        }
)
public abstract class SessionMapper
        implements EntityMapper<SessionDto, Session> {

    @Autowired
    protected TeacherService teacherService;

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(
            target = "teacher",
            expression = "java(sessionDto.getTeacher_id() != null ? this.teacherService.findById(sessionDto.getTeacher_id()) : null)"
    )
    public abstract Session toEntity(SessionDto sessionDto);

    @Override
    @Mapping(source = "teacher.id", target = "teacher_id")
    @Mapping(
            target = "users",
            expression = "java(Optional.ofNullable(session.getUsers()).orElseGet(Collections::emptyList).stream().map(user -> user.getId()).collect(Collectors.toList()))"
    )
    public abstract SessionDto toDto(Session session);
}
