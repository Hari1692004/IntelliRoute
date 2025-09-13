package com.intelliroute.ticket.repository;

import com.intelliroute.common.model.Department;
import com.intelliroute.common.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends BaseRepository<Department> {
    Optional<Department> findByName(String name);
    boolean existsByName(String name);
}
