package com.proyectoGraduacionV20.backend.config;

import com.proyectoGraduacionV20.backend.dto.request.EmployeeCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.EmployeeResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.UserResponseDTO;
import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.enums.Shift;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.repository.EmployeeRepository;
import com.proyectoGraduacionV20.backend.repository.RoleRepository;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import com.proyectoGraduacionV20.backend.service.EmployeeService;
import com.proyectoGraduacionV20.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@hotel.local";
    private static final String DEFAULT_EMPLOYEE_NUMBER = "EMP-0001";

    private static final Map<Role, String> ROLE_DESCRIPTIONS = Map.of(
            Role.ADMIN, "Administrador general del sistema",
            Role.RECEPCIONIST, "Recepción, check-in/check-out y gestión de cuentas",
            Role.HOUSE_KEEPING, "Limpieza y acondicionamiento de habitaciones",
            Role.MAINTENANCE, "Mantenimiento edilicio y reparaciones",
            Role.RELIEF_STAFF, "Personal de refuerzo / cobertura operativa",
            Role.GUEST, "Huésped con acceso de consulta y autogestión"
    );

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final UserService userService;
    private final EmployeeService employeeService;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Iniciando carga de datos base...");
        initRoles();
        UserResponseDTO user = initGuestUser();
        initAdminEmployee(user.getId());
        log.info("Carga de datos base finalizada.");
    }

    private void initRoles() {
        log.info("Iniciando carga de roles base...");
        int created = 0;

        for (Role role : Role.values()) {
            if (roleRepository.findByRole(role).isEmpty()) {
                RoleEntity entity = RoleEntity.builder()
                        .role(role)
                        .description(ROLE_DESCRIPTIONS.getOrDefault(role, role.name()))
                        .build();
                roleRepository.save(entity);
                created++;
                log.info("Rol creado: {}", role);
            } else {
                log.debug("Rol ya existente, se omite: {}", role);
            }
        }

        log.info("Carga de roles finalizada. Nuevos creados: {}, Total enum: {}", created, Role.values().length);
    }

    private UserResponseDTO initGuestUser() {
        return userRepository.findByUsername(DEFAULT_ADMIN_USERNAME)
                .map(existing -> {
                    log.debug("Usuario base ya existente, se omite creación: {}", existing.getUsername());
                    return UserResponseDTO.builder()
                            .id(existing.getId())
                            .username(existing.getUsername())
                            .email(existing.getEmail())
                            .enabled(existing.getEnabled())
                            .build();
                })
                .orElseGet(() -> {
                    UserCreateRequestDTO request = UserCreateRequestDTO.builder()
                            .username(DEFAULT_ADMIN_USERNAME)
                            .password("admin123")
                            .name("Admin")
                            .surname("Sistema")
                            .dni("99999999")
                            .gender("N/A")
                            .email(DEFAULT_ADMIN_EMAIL)
                            .phoneNumber("2230000000")
                            .address("Mar del Plata")
                            .birthDay(LocalDate.of(1990, 1, 1))
                            .build();

                    UserResponseDTO created = userService.create(request);
                    log.info("Usuario base creado con rol GUEST: id={}, username={}", created.getId(), created.getUsername());
                    return created;
                });
    }

    private void initAdminEmployee(Long userId) {
        if (employeeRepository.existsByUserEntityId(userId)) {
            log.debug("Empleado ya existente para userId={}, se omite creación.", userId);
            return;
        }

        EmployeeCreateRequestDTO request = EmployeeCreateRequestDTO.builder()
                .userId(userId)
                .emergencyPhoneNumber("2230000001")
                .employeeNumber(DEFAULT_EMPLOYEE_NUMBER)
                .hireDate(LocalDate.now())
                .shift(Shift.MORNING)
                .salary(0.0)
                .roles(Set.of(Role.ADMIN))
                .build();

        EmployeeResponseDTO created = employeeService.create(request);
        log.info(
                "Empleado ADMIN creado y vinculado: employeeId={}, userId={}, employeeNumber={}",
                created.getId(),
                created.getUserId(),
                created.getEmployeeNumber()
        );
    }
}