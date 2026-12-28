package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(RoleEntity::getRole)
                .filter(role -> role != null)
                .map(Enum::name)
                .map(String::trim)
                .filter(name -> !name.isBlank())
                .map(name -> name.startsWith("ROLE_") ? name : "ROLE_" + name)
                .map(SimpleGrantedAuthority::new)
                .toList();

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(!Boolean.TRUE.equals(user.getAccountNonExpired()))
                .accountLocked(!Boolean.TRUE.equals(user.getAccountNonLocked()))
                .credentialsExpired(!Boolean.TRUE.equals(user.getCredentialsNonExpired()))
                .disabled(!Boolean.TRUE.equals(user.getEnabled()))
                .build();
    }
}