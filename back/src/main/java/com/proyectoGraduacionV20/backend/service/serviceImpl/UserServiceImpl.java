package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserPasswordChangeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.UserResponseDTO;
import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.exception.BusinessRuleException;
import com.proyectoGraduacionV20.backend.exception.DuplicateResourceException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.UserMapper;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import com.proyectoGraduacionV20.backend.repository.RoleRepository;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import com.proyectoGraduacionV20.backend.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserResponseDTO> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    @Override
    public UserResponseDTO findById(Long id) {
        return userMapper.toResponseDTO(getUserOrThrow(id));
    }

    @Override
    public UserResponseDTO findByUsername(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return userMapper.toResponseDTO(user);
    }

    @Override
    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        RoleEntity defaultRole = roleRepository.findByRole(Role.GUEST)
                .orElseThrow(() -> new ResourceNotFoundException("Default role not found"));

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        UserEntity entity = userMapper.toEntity(request, encodedPassword, Set.of(defaultRole));

        return userMapper.toResponseDTO(userRepository.save(entity));
    }

    @Override
    @Transactional
    public UserResponseDTO updateProfile(Long id, UserUpdateRequestDTO request) {
        UserEntity user = getUserOrThrow(id);

        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(user.getPhoneNumber())
                && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("Phone number already exists: " + request.getPhoneNumber());
        }

        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setGender(request.getGender());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setAddress(request.getAddress());
        user.setBirthDay(request.getBirthDay());

        return userMapper.toResponseDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Long id, UserPasswordChangeRequestDTO request) {
        UserEntity user = getUserOrThrow(id);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        UserEntity user = getUserOrThrow(id);
        user.setEnabled(false);
        userRepository.save(user);
    }

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional
    public void updateProfilePicture(Long id, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Debés seleccionar una imagen.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessRuleException("Formato no permitido. Usá JPG, PNG o WEBP.");
        }

        if (file.getSize() > MAX_AVATAR_BYTES) {
            throw new BusinessRuleException("La imagen supera el tamaño máximo permitido (2 MB).");
        }

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        try {
            user.setProfilePicture(file.getBytes());
            userRepository.save(user);
        } catch (IOException e) {
            throw new BusinessRuleException("No se pudo procesar la imagen.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getProfilePicture(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        if (user.getProfilePicture() == null || user.getProfilePicture().length == 0) {
            throw new ResourceNotFoundException("El usuario no tiene foto de perfil.");
        }

        return user.getProfilePicture();
    }

}