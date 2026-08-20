package com.ngolik.authservice.service;

import java.util.Optional;

import com.ngolik.authservice.dto.UserDTO;
import com.ngolik.authservice.entity.User;
import com.ngolik.authservice.repository.UserRepository;
import com.ngolik.authservice.service.cognito.AuthService;
import com.ngolik.authservice.service.exception.ResourceNotFoundException;
import com.ngolik.authservice.service.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getUserByUsername_returnsDto_whenUserExists() {
        User user = new User();
        user.setUsername("jdoe");
        UserDTO dto = new UserDTO();
        dto.setUsername("jdoe");

        when(userRepository.findByUsername("jdoe")).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(dto);

        UserDTO result = userService.getUserByUsername("jdoe");

        assertThat(result).isSameAs(dto);
        verifyNoInteractions(authService);
    }

    @Test
    void getUserByUsername_throwsResourceNotFoundException_whenUserMissing() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByUsername("ghost"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("ghost");
    }
}
