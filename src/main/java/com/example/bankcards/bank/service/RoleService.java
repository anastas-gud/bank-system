package com.example.bankcards.bank.service;

import com.example.bankcards.bank.entity.Role;
import com.example.bankcards.bank.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {
    private final RoleRepository roleRepository;
    @Autowired
    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    public List<Role> findAll() {
        return roleRepository.findAll();
    }
    public Role findById(Long id) {
        return roleRepository.findById(id).orElse(null);
    }
    public Role save(Role role) {
        return roleRepository.save(role);
    }
    public void delete(Role role) {
        roleRepository.delete(role);
    }
}
