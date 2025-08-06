package com.banking.user.service;

import com.banking.user.dto.AuthResponseDto;
import com.banking.user.dto.UserLoginDto;
import com.banking.user.dto.UserRegistrationDto;
import com.banking.user.dto.UserResponseDto;
import com.banking.user.entity.User;
import com.banking.user.exception.UserAlreadyExistsException;
import com.banking.user.exception.UserNotFoundException;
import com.banking.user.mapper.UserMapper;
import com.banking.user.repository.UserRepository;
import com.banking.user.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDto registrationDto;
    private UserLoginDto loginDto;
    private User user;
    private UserResponseDto userResponseDto;

    @BeforeEach
    void setUp() {
        registrationDto = new UserRegistrationDto();
        registrationDto.setUsername("testuser");
        registrationDto.setEmail("test@example.com");
        registrationDto.setPassword("password123");
        registrationDto.setFirstName("Test");
        registrationDto.setLastName("User");

        loginDto = new UserLoginDto();
        loginDto.setUsername("testuser");
        loginDto.setPassword("password123");

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setRole(User.UserRole.CUSTOMER);
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        userResponseDto = new UserResponseDto();
        userResponseDto.setId(1L);
        userResponseDto.setUsername("testuser");
        userResponseDto.setEmail("test@example.com");
        userResponseDto.setFirstName("Test");
        userResponseDto.setLastName("User");
        userResponseDto.setRole(User.UserRole.CUSTOMER);
        userResponseDto.setStatus(User.UserStatus.ACTIVE);
    }

    @Test
    void registerUser_Success() {
        // Arrange
        when(userRepository.existsByUsername(registrationDto.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registrationDto.getEmail())).thenReturn(false);
        when(userMapper.toEntity(registrationDto)).thenReturn(user);
        when(passwordEncoder.encode(registrationDto.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);
        when(jwtUtil.generateTokenWithUserIdAndRole(user.getUsername(), user.getId(), user.getRole().name()))
                .thenReturn("jwt-token");

        // Act
        AuthResponseDto result = userService.registerUser(registrationDto);

        // Assert
        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(userResponseDto, result.getUser());

        verify(userRepository).existsByUsername(registrationDto.getUsername());
        verify(userRepository).existsByEmail(registrationDto.getEmail());
        verify(userRepository).save(any(User.class));
        verify(jwtUtil).generateTokenWithUserIdAndRole(user.getUsername(), user.getId(), user.getRole().name());
    }

    @Test
    void registerUser_UserAlreadyExists_ThrowsException() {
        // Arrange
        when(userRepository.existsByUsername(registrationDto.getUsername())).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.registerUser(registrationDto);
        });

        verify(userRepository).existsByUsername(registrationDto.getUsername());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUser_EmailAlreadyExists_ThrowsException() {
        // Arrange
        when(userRepository.existsByUsername(registrationDto.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registrationDto.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.registerUser(registrationDto);
        });

        verify(userRepository).existsByEmail(registrationDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginUser_Success() {
        // Arrange
        when(userRepository.findByUsername(loginDto.getUsername())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginDto.getPassword(), user.getPassword())).thenReturn(true);
        when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);
        when(jwtUtil.generateTokenWithUserIdAndRole(user.getUsername(), user.getId(), user.getRole().name()))
                .thenReturn("jwt-token");

        // Act
        AuthResponseDto result = userService.loginUser(loginDto);

        // Assert
        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(userResponseDto, result.getUser());

        verify(userRepository).findByUsername(loginDto.getUsername());
        verify(passwordEncoder).matches(loginDto.getPassword(), user.getPassword());
        verify(jwtUtil).generateTokenWithUserIdAndRole(user.getUsername(), user.getId(), user.getRole().name());
    }

    @Test
    void loginUser_UserNotFound_ThrowsException() {
        // Arrange
        when(userRepository.findByUsername(loginDto.getUsername())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            userService.loginUser(loginDto);
        });

        verify(userRepository).findByUsername(loginDto.getUsername());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateTokenWithUserId(anyString(), anyLong());
    }

    @Test
    void loginUser_InvalidPassword_ThrowsException() {
        // Arrange
        when(userRepository.findByUsername(loginDto.getUsername())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginDto.getPassword(), user.getPassword())).thenReturn(false);

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            userService.loginUser(loginDto);
        });

        verify(userRepository).findByUsername(loginDto.getUsername());
        verify(passwordEncoder).matches(loginDto.getPassword(), user.getPassword());
        verify(jwtUtil, never()).generateTokenWithUserId(anyString(), anyLong());
    }

    @Test
    void getUserById_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);

        // Act
        UserResponseDto result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(userResponseDto, result);

        verify(userRepository).findById(1L);
        verify(userMapper).toResponseDto(user);
    }

    @Test
    void getUserById_UserNotFound_ThrowsException() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserById(1L);
        });

        verify(userRepository).findById(1L);
        verify(userMapper, never()).toResponseDto(any(User.class));
    }

    @Test
    void getAllUsers_Success() {
        // Arrange
        List<User> users = Arrays.asList(user);
        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);

        // Act
        List<UserResponseDto> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(userResponseDto, result.get(0));

        verify(userRepository).findAll();
        verify(userMapper).toResponseDto(user);
    }

    @Test
    void getUserByUsername_Success() {
        // Arrange
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);

        // Act
        UserResponseDto result = userService.getUserByUsername("testuser");

        // Assert
        assertNotNull(result);
        assertEquals(userResponseDto, result);

        verify(userRepository).findByUsername("testuser");
        verify(userMapper).toResponseDto(user);
    }

    @Test
    void getUserByUsername_UserNotFound_ThrowsException() {
        // Arrange
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserByUsername("nonexistent");
        });

        verify(userRepository).findByUsername("nonexistent");
        verify(userMapper, never()).toResponseDto(any(User.class));
    }
}
