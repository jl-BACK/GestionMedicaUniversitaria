package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateSpecialtyRequest;
import com.universidad.reservas.dto.response.SpecialtyResponse;
import java.util.List;

public interface SpecialtyService {
    SpecialtyResponse create(CreateSpecialtyRequest request);
    List<SpecialtyResponse> findAll();
    SpecialtyResponse update(Long id, CreateSpecialtyRequest request);
    void delete(Long id);
}
