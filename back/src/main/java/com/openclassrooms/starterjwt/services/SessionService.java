package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SessionMapper sessionMapper;
    private final TeacherService teacherService;

    public SessionService(SessionRepository sessionRepository,
                          UserRepository userRepository,
                          SessionMapper sessionMapper,
                          TeacherService teacherService) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.sessionMapper = sessionMapper;
        this.teacherService = teacherService;
    }

    public SessionDto create(SessionDto sessionDto) {
        Session session = this.toSession(sessionDto);

        session.setId(null);
        session.setUsers(new ArrayList<>());

        return this.sessionMapper.toDto(
                this.sessionRepository.save(session)
        );
    }

    public void delete(Long id) {
        Session session = this.findById(id);

        this.sessionRepository.delete(session);
    }

    @Transactional(readOnly = true)
    public List<SessionDto> findAll() {
        return this.sessionMapper.toDto(
                this.sessionRepository.findAll()
        );
    }

    @Transactional(readOnly = true)
    public SessionDto getById(Long id) {
        return this.sessionMapper.toDto(
                this.findById(id)
        );
    }

    public SessionDto update(Long id, SessionDto sessionDto) {
        Session session = this.toSession(sessionDto);
        Session existingSession = this.findById(id);

        existingSession.setName(session.getName());
        existingSession.setDate(session.getDate());
        existingSession.setDescription(session.getDescription());
        existingSession.setTeacher(session.getTeacher());

        return this.sessionMapper.toDto(
                this.sessionRepository.save(existingSession)
        );
    }

    public void participate(Long id, Long userId,
                            Long authenticatedUserId) {

        this.checkCurrentUser(userId, authenticatedUserId);

        Session session = this.findById(id);

        User user = this.userRepository.findById(userId)
                .orElseThrow(NotFoundException::new);

        if (this.isParticipant(session, userId)) {
            throw new BadRequestException();
        }

        session.getUsers().add(user);

        this.sessionRepository.save(session);
    }

    public void noLongerParticipate(Long id, Long userId,
                                    Long authenticatedUserId) {

        this.checkCurrentUser(userId, authenticatedUserId);

        Session session = this.findById(id);

        if (!this.isParticipant(session, userId)) {
            throw new BadRequestException();
        }

        session.getUsers().removeIf(
                user -> Objects.equals(user.getId(), userId)
        );

        this.sessionRepository.save(session);
    }

    private Session findById(Long id) {
        return this.sessionRepository.findById(id)
                .orElseThrow(NotFoundException::new);
    }

    private Session toSession(SessionDto sessionDto) {
        Session session = this.sessionMapper.toEntity(sessionDto);

        if (sessionDto.getTeacher_id() != null) {
            session.setTeacher(
                    this.teacherService.findById(
                            sessionDto.getTeacher_id()
                    )
            );
        }

        return session;
    }

    private boolean isParticipant(Session session, Long userId) {
        return session.getUsers().stream()
                .anyMatch(user ->
                        Objects.equals(user.getId(), userId));
    }

    private void checkCurrentUser(Long userId,
                                  Long authenticatedUserId) {

        if (authenticatedUserId == null
                || !Objects.equals(userId, authenticatedUserId)) {

            throw new AccessDeniedException(
                    "You are not allowed to perform this action"
            );
        }
    }
}
