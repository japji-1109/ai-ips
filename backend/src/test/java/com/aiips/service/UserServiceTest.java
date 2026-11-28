package com.aiips.service;

import com.aiips.dto.UserDto;
import com.aiips.exception.DuplicateResourceException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.integration.firebase.FirebaseAuthService;
import com.aiips.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FirebaseAuthService firebaseAuthService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_success() {
        when(userRepository.findByUid("uid-1")).thenReturn(Optional.empty());
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepository.save(any(UserDto.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.registerUser("uid-1", "alice@example.com", "Alice");

        assertThat(result.getUid()).isEqualTo("uid-1");
        assertThat(result.getRole()).isEqualTo("CANDIDATE");
        verify(userRepository).save(any(UserDto.class));
    }

    @Test
    void registerUser_duplicateUid_throwsException() {
        when(userRepository.findByUid("uid-1"))
                .thenReturn(Optional.of(UserDto.builder().uid("uid-1").build()));

        assertThatThrownBy(() -> userService.registerUser("uid-1", "alice@example.com", "Alice"))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getUserByUid_notFound_throwsException() {
        when(userRepository.findByUid("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByUid("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
