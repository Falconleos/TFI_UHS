package com.proyectoGraduacionV20.backend.controller;

import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserPasswordChangeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.UserResponseDTO;
import com.proyectoGraduacionV20.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Authentication authentication) {
        return ResponseEntity.ok(userService.findByUsername(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF', 'HOUSE_KEEPING', 'MAINTENANCE')")
    public ResponseEntity<List<UserResponseDTO>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or @userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or (authentication != null and authentication.name == #username)")
    public ResponseEntity<UserResponseDTO> findByUsername(@PathVariable String username, Authentication authentication) {
        return ResponseEntity.ok(userService.findByUsername(username));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF', 'GUEST') or isAnonymous()")
    public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserCreateRequestDTO request) {
        UserResponseDTO created = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or @userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<UserResponseDTO> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDTO request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(userService.updateProfile(id, request));
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("@userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody UserPasswordChangeRequestDTO request,
            Authentication authentication
    ) {
        userService.changePassword(id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or @userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<Void> disable(@PathVariable Long id, Authentication authentication) {
        userService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or @userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<Void> uploadProfilePicture(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        userService.updateProfilePicture(id, file);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/profile-picture")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONIST', 'RELIEF_STAFF') or @userSecurity.isOwner(#id, authentication)")
    public ResponseEntity<byte[]> getProfilePicture(
            @PathVariable Long id,
            Authentication authentication
    ) {
        byte[] image = userService.getProfilePicture(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG) // o detectado si guardás tipo
                .body(image);
    }
}