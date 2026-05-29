package com.universidad.reservas.entity;

import com.universidad.reservas.entity.enums.OfficeStatus;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "offices")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Office {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String number;

    @Column(nullable = false, length = 100)
    private String location;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OfficeStatus status = OfficeStatus.ACTIVE;

    @OneToMany(mappedBy = "office", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Appointment> appointments = new ArrayList<>();
}
