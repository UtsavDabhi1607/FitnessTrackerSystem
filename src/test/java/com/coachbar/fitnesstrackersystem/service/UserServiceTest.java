package com.coachbar.fitnesstrackersystem.service;

import com.coachbar.fitnesstrackersystem.enums.FitnessLevel;
import com.coachbar.fitnesstrackersystem.enums.Gender;
import com.coachbar.fitnesstrackersystem.enums.Role;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setAge(25);
        testUser.setGender(Gender.MALE);
        testUser.setHeight(175.0);
        testUser.setWeight(70.0);
        testUser.setFitnessLevel(FitnessLevel.INTERMEDIATE);
        testUser.setRole(Role.USER);
    }
    
    @Test
    void createUser_Success() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        User result = userService.createUser(testUser);
        
        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userRepository).existsByUsername(testUser.getUsername());
        verify(userRepository).existsByEmail(testUser.getEmail());
        verify(passwordEncoder).encode(testUser.getPassword());
        verify(userRepository).save(testUser);
    }
    
    @Test
    void createUser_UsernameExists_ThrowsException() {
        when(userRepository.existsByUsername(anyString())).thenReturn(true);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(testUser));
        assertEquals("Username already exists: " + testUser.getUsername(), exception.getMessage());
        verify(userRepository).existsByUsername(testUser.getUsername());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void createUser_EmailExists_ThrowsException() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(testUser));
        assertEquals("Email already exists: " + testUser.getEmail(), exception.getMessage());
        verify(userRepository).existsByUsername(testUser.getUsername());
        verify(userRepository).existsByEmail(testUser.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        
        Optional<User> result = userService.getUserById(1L);
        
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
        verify(userRepository).findById(1L);
    }
    
    @Test
    void getUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        Optional<User> result = userService.getUserById(1L);
        
        assertFalse(result.isPresent());
        verify(userRepository).findById(1L);
    }
    
    @Test
    void getUserByUsername_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        
        Optional<User> result = userService.getUserByUsername("testuser");
        
        assertTrue(result.isPresent());
        assertEquals(testUser, result.get());
        verify(userRepository).findByUsername("testuser");
    }
    
    @Test
    void updateUser_Success() {
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername("oldusername");
        existingUser.setEmail("old@example.com");
        existingUser.setPassword("oldPassword");
        
        User updateData = new User();
        updateData.setUsername("newusername");
        updateData.setEmail("new@example.com");
        updateData.setFirstName("New");
        updateData.setLastName("Name");
        updateData.setAge(30);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByUsername("newusername")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(existingUser);
        
        User result = userService.updateUser(1L, updateData);
        
        assertNotNull(result);
        assertEquals("newusername", result.getUsername());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals(30, result.getAge());
        verify(userRepository).findById(1L);
        verify(userRepository).existsByUsername("newusername");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).save(existingUser);
    }
    
    @Test
    void updateUser_UserNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(1L, testUser));
        assertEquals("User not found with ID: 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void deleteUser_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        
        userService.deleteUser(1L);
        
        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }
    
    @Test
    void deleteUser_UserNotFound_ThrowsException() {
        when(userRepository.existsById(1L)).thenReturn(false);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser(1L));
        assertEquals("User not found with ID: 1", exception.getMessage());
        verify(userRepository).existsById(1L);
        verify(userRepository, never()).deleteById(anyLong());
    }
    
    @Test
    void getAllUsers_Success() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(users);
        
        List<User> result = userService.getAllUsers();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser, result.get(0));
        verify(userRepository).findAll();
    }
    
    @Test
    void getUsersByRole_Success() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findByRole(Role.USER)).thenReturn(users);
        
        List<User> result = userService.getUsersByRole(Role.USER);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser, result.get(0));
        verify(userRepository).findByRole(Role.USER);
    }
    
    @Test
    void searchUsersByName_Success() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findByNameContainingIgnoreCase("test")).thenReturn(users);
        
        List<User> result = userService.searchUsersByName("test");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser, result.get(0));
        verify(userRepository).findByNameContainingIgnoreCase("test");
    }
    
    @Test
    void usernameExists_ReturnsTrue() {
        when(userRepository.existsByUsername("testuser")).thenReturn(true);
        
        boolean result = userService.usernameExists("testuser");
        
        assertTrue(result);
        verify(userRepository).existsByUsername("testuser");
    }
    
    @Test
    void emailExists_ReturnsTrue() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        
        boolean result = userService.emailExists("test@example.com");
        
        assertTrue(result);
        verify(userRepository).existsByEmail("test@example.com");
    }
    
    @Test
    void loadUserByUsername_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        
        User result = (User) userService.loadUserByUsername("testuser");
        
        assertNotNull(result);
        assertEquals(testUser, result);
        verify(userRepository).findByUsername("testuser");
    }
    
    @Test
    void loadUserByUsername_NotFound_ThrowsException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("nonexistent"));
        verify(userRepository).findByUsername("nonexistent");
    }
}
