package com.universidad.reservas.repository;

import com.universidad.reservas.BaseIntegrationTest;
import com.universidad.reservas.entity.Office;
import com.universidad.reservas.entity.enums.OfficeStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OfficeRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private OfficeRepository officeRepository;

    @BeforeEach
    void setUp() {
        officeRepository.deleteAll();
    }
    @Test
    @DisplayName("Debe buscar consultorios por estado activo")
    void shouldFindOfficesByStatus() {
        Office office = Office.builder()
                .number("101-A")
                .location("1")
                .status(OfficeStatus.ACTIVE)
                .build();
        officeRepository.save(office);

        List<Office> actives = officeRepository.findByStatus(OfficeStatus.ACTIVE);

        assertThat(actives).isNotEmpty();
        assertThat(actives.stream().anyMatch(o -> o.getNumber().equals("101-A"))).isTrue();
    }
}
