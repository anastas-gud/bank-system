package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.dto.UserDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.Role;
import com.example.bankcards.bank.entity.User;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.exception.ResourceNotFoundException;
import com.example.bankcards.bank.repository.RoleRepository;
import com.example.bankcards.bank.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    @Autowired
    public UserService(UserRepository userRepository, RoleRepository roleRepository){
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }
    @Transactional
    public UserDTO updateUserRoles(Long userId, Set<String> roles) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Set<Role> newRoles = new HashSet<>();
        for (String roleName : roles) {
            Role role = roleRepository.findByName(Role.ERole.valueOf(roleName))
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            newRoles.add(role);
        }

        user.setRoles(newRoles);
        user = userRepository.save(user);
        return convertToDTO(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getCards().isEmpty()) {
            throw new BusinessException("Cannot delete user with cards");
        }

        userRepository.delete(user);
    }
    public Page<UserDTO> getAllUsers(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    private UserDTO convertToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(x->x.getName().name()).collect(Collectors.toSet()))
                .build();
    }
}
