package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.UserDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.Role;
import com.example.bankcards.bank.entity.User;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.exception.ResourceNotFoundException;
import com.example.bankcards.bank.repository.RoleRepository;
import com.example.bankcards.bank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @InjectMocks
    private UserService userService;
    @Test
    void updateUserRoles_Success() {
        User user = new User();
        user.setId(1L);
        Role role = new Role();
        role.setName(Role.ERole.ROLE_ADMIN);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));
        when(roleRepository.findByName(any())).thenReturn(Optional.of(role));
        when(userRepository.save(any())).thenReturn(user);

        UserDTO result = userService.updateUserRoles(1L, Set.of("ROLE_ADMIN"));

        assertEquals(1, result.getRoles().size());
        assertTrue(result.getRoles().contains("ROLE_ADMIN"));
    }
    @Test
    void updateUserRoles_UserNotFound_Fail() {
        Long userId = 999L;
        Set<String> roles = Set.of("ROLE_USER");

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUserRoles(userId, roles));

        assertEquals("User not found", exception.getMessage());
    }
    @Test
    void deleteUser_Success() {
        User user = new User();
        user.setCards(Collections.emptyList());

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(user);
    }
    @Test
    void deleteUser_WithCards_Fail() {
        User user = new User();
        user.setCards(List.of(new Card()));

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        assertThrows(BusinessException.class, () -> userService.deleteUser(1L));
    }
    @Test
    void deleteUser_UserNotFound_Fail() {
        User user = new User();
        user.setCards(List.of(new Card()));

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.deleteUser(1L));

        assertEquals("User not found", exception.getMessage());
    }
    @Test
    void getAllUsers_Success() {
        User user = new User();
        user.setId(1L);
        Page<User> page = new PageImpl<>(List.of(user));

        when(userRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<UserDTO> result = userService.getAllUsers(0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
    }
}
