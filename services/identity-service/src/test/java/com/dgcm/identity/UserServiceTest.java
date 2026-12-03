package com.dgcm.identity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.UserNotFoundException;
import com.dgcm.identity.repository.UserRepository;
import com.dgcm.identity.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private IdentityEventPublisher eventPublisher;

    @Test
    void getUserReturnsExistingUser() {
        UUID userId = UUID.randomUUID();
        User user = mock(User.class);

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(user));

        UserService service = new UserService(
            userRepository,
            passwordEncoder,
            eventPublisher);

        assertSame(user, service.getUser(userId));
    }

    @Test
    void getUserThrowsWhenMissing() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
            .thenReturn(Optional.empty());

        UserService service = new UserService(
            userRepository,
            passwordEncoder,
            eventPublisher);

        assertThrows(
            UserNotFoundException.class,
            () -> service.getUser(userId));
    }
}