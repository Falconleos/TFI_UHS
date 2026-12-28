package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.EmployeeCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.EmployeeRolesUpdateDTO;
import com.proyectoGraduacionV20.backend.dto.response.EmployeeResponseDTO;
import com.proyectoGraduacionV20.backend.exception.DuplicateResourceException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.EmployeeMapper;
import com.proyectoGraduacionV20.backend.model.EmployeeEntity;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import com.proyectoGraduacionV20.backend.repository.EmployeeRepository;
import com.proyectoGraduacionV20.backend.repository.RoleRepository;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import com.proyectoGraduacionV20.backend.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            EmployeeMapper employeeMapper
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<EmployeeResponseDTO> findAll() {
        return employeeMapper.toResponseDtoList(employeeRepository.findAll());
    }

    @Override
    public EmployeeResponseDTO findById(Long id) {
        return employeeMapper.toResponseDto(getEmployeeOrThrow(id));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO create(EmployeeCreateRequestDTO request) {
        if (employeeRepository.existsByUserEntityId(request.getUserId())) {
            throw new DuplicateResourceException("Employee already exists for user id: " + request.getUserId());
        }
        if (request.getEmployeeNumber() != null && employeeRepository.existsByEmployeeNumber(request.getEmployeeNumber())) {
            throw new DuplicateResourceException("Employee number already exists: " + request.getEmployeeNumber());
        }

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        Set<RoleEntity> roles = resolveRoles(request.getRoles());
        syncUserRoles(user, roles);

        EmployeeEntity entity = employeeMapper.toEntity(request, user, roles);
        return employeeMapper.toResponseDto(employeeRepository.save(entity));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateRoles(Long id, EmployeeRolesUpdateDTO request) {
        EmployeeEntity entity = getEmployeeOrThrow(id);
        Set<RoleEntity> roles = resolveRoles(request.getRoles());

        entity.setRoles(roles);
        syncUserRoles(entity.getUserEntity(), roles);

        return employeeMapper.toResponseDto(employeeRepository.save(entity));
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        EmployeeEntity entity = getEmployeeOrThrow(id);
        entity.setActive(false);
        employeeRepository.save(entity);
    }

    private void syncUserRoles(UserEntity user, Set<RoleEntity> roles) {
        if (user == null) {
            return;
        }
        user.setRoles(new HashSet<>(roles));
        userRepository.save(user);
    }

    private Set<RoleEntity> resolveRoles(Set<com.proyectoGraduacionV20.backend.enums.Role> roleEnums) {
        if (roleEnums == null || roleEnums.isEmpty()) {
            return new HashSet<>();
        }
        Set<RoleEntity> resolved = new HashSet<>();
        for (com.proyectoGraduacionV20.backend.enums.Role roleEnum : roleEnums) {
            RoleEntity roleEntity = roleRepository.findByRole(roleEnum)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleEnum));
            resolved.add(roleEntity);
        }
        return resolved;
    }

    private EmployeeEntity getEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
}