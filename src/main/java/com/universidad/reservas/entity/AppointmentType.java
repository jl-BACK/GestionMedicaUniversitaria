package com.universidad.reservas.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointment_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppointmentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(length = 255)
    private String description;

    @OneToMany(mappedBy = "appointmentType", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Appointment> appointments = new ArrayList<>();
}
