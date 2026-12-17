package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    public SessionService(SessionRepository sessionRepository,
                          UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Session create(Session session) {
        session.setId(null);
        session.setUsers(new ArrayList<>());

        return this.sessionRepository.save(session);
    }

    @Transactional
    public void delete(Long id) {
        Session session = this.getById(id);

        this.sessionRepository.delete(session);
    }

    public List<Session> findAll() {
        return this.sessionRepository.findAll();
    }

    public Session getById(Long id) {
        return this.sessionRepository.findById(id)
                .orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Session update(Long id, Session session) {
        Session existingSession = this.getById(id);

        existingSession.setName(session.getName());
        existingSession.setDate(session.getDate());
        existingSession.setDescription(session.getDescription());
        existingSession.setTeacher(session.getTeacher());

        return this.sessionRepository.save(existingSession);
    }

    @Transactional
    public void participate(Long id, Long userId) {
        Session session = this.getById(id);

        User user = this.userRepository.findById(userId)
                .orElseThrow(NotFoundException::new);

        if (isParticipant(session, userId)) {
            throw new BadRequestException();
        }

        session.getUsers().add(user);

        this.sessionRepository.save(session);
    }

    @Transactional
    public void noLongerParticipate(Long id, Long userId) {
        Session session = this.getById(id);

        if (!isParticipant(session, userId)) {
            throw new BadRequestException();
        }

        session.getUsers().removeIf(
                user -> Objects.equals(user.getId(), userId));

        this.sessionRepository.save(session);
    }

    private boolean isParticipant(Session session, Long userId) {
        return session.getUsers().stream()
                .anyMatch(user ->
                        Objects.equals(user.getId(), userId));
    }
}
