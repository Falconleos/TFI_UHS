package com.proyectoGraduacionV20.backend.model;
import com.proyectoGraduacionV20.backend.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", columnDefinition = "VARCHAR(30)", unique = true, nullable = false)
    private Role role;

    @Column(length = 250)
    private String description;
}