package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.TeacherService;
import com.openclassrooms.starterjwt.services.UserService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public abstract class SessionMapper implements EntityMapper<SessionDto, Session> {

    @Autowired
    protected TeacherService teacherService;

    @Autowired
    protected UserService userService;

    @Override
    @Mapping(target = "teacher", expression = "java(sessionDto.getTeacher_id() != null ? teacherService.findById(sessionDto.getTeacher_id()) : null)")
    @Mapping(target = "users", expression = "java(mapUsers(sessionDto.getUsers()))")
    public abstract Session toEntity(SessionDto sessionDto);

    @Override
    @Mapping(source = "teacher.id", target = "teacher_id")
    @Mapping(target = "users", expression = "java(mapUserIds(session.getUsers()))")
    public abstract SessionDto toDto(Session session);

    protected List<User> mapUsers(List<Long> userIds) {
        return Optional.ofNullable(userIds)
                .orElseGet(Collections::emptyList)
                .stream()
                .map(userService::getById)
                .collect(Collectors.toList());
    }

    protected List<Long> mapUserIds(List<User> users) {
        return Optional.ofNullable(users)
                .orElseGet(Collections::emptyList)
                .stream()
                .map(User::getId)
                .collect(Collectors.toList());
    }
}
