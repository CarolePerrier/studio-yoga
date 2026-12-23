package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       SessionRepository sessionRepository,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserDto getById(Long id, String username) {
        User user = this.findById(id);

        this.checkOwnership(user, username);

        return this.userMapper.toDto(user);
    }

    public void delete(Long id, String username) {
        User user = this.findById(id);

        this.checkOwnership(user, username);

        this.sessionRepository.deleteParticipationsByUserId(id);
        this.userRepository.delete(user);
    }

    private User findById(Long id) {
        return this.userRepository.findById(id)
                .orElseThrow(NotFoundException::new);
    }

    private void checkOwnership(User user, String username) {
        if (username == null
                || !Objects.equals(username, user.getEmail())) {

            throw new AccessDeniedException(
                    "You are not allowed to access this account"
            );
        }
    }
}
