package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.UserDto;
import com.intelliroute.common.service.BaseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService extends BaseService<UserDto, UUID> {
    boolean existsByEmail(String email);
    boolean existsByEmployeeId(String employeeId);
    UserDto findByEmail(String email);
    UserDto findByEmployeeId(String employeeId);
    Page<UserDto> findByDepartmentId(UUID departmentId, Pageable pageable);
    Page<UserDto> search(String query, Pageable pageable);
}
