package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateOfficeRequest;
import com.universidad.reservas.dto.request.UpdateOfficeRequest;
import com.universidad.reservas.dto.response.OfficeResponse;
import java.util.List;

public interface OfficeService {
    OfficeResponse create(CreateOfficeRequest request);
    List<OfficeResponse> findAll();
    OfficeResponse update(Long id, UpdateOfficeRequest request);
    void delete(Long id);
}
