package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.DepartmentDto;
import com.intelliroute.common.service.BaseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface DepartmentService extends BaseService<DepartmentDto, UUID> {
    boolean existsByName(String name);
    DepartmentDto findByName(String name);
    Page<DepartmentDto> search(String query, Pageable pageable);
}
