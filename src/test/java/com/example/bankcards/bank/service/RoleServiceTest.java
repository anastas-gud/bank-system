package com.example.bankcards.bank.service;

import com.example.bankcards.bank.entity.Role;
import com.example.bankcards.bank.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {
    @Mock
    private RoleRepository roleRepository;
    @InjectMocks
    private RoleService roleService;
    @Test
    void findAll_Success() {
        Role role1 = new Role();
        Role role2 = new Role();
        when(roleRepository.findAll()).thenReturn(Arrays.asList(role1, role2));

        assertEquals(2, roleService.findAll().size());
    }

    @Test
    void findById_Success() {
        Role role = new Role();
        role.setId(1L);
        when(roleRepository.findById(any())).thenReturn(Optional.of(role));

        assertEquals(1L, roleService.findById(1L).getId());
    }

    @Test
    void save_Success() {
        Role role = new Role();
        when(roleRepository.save(any())).thenReturn(role);

        assertNotNull(roleService.save(role));
    }

    @Test
    void delete_Success() {
        Role role = new Role();
        roleService.delete(role);
        verify(roleRepository, times(1)).delete(role);
    }
}
