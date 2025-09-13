package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.dto.DepartmentDto;
import com.intelliroute.common.exception.ResourceAlreadyExistsException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.service.BaseServiceImpl;
import com.intelliroute.ticket.config.CacheConfig;
import com.intelliroute.ticket.repository.DepartmentRepository;
import com.intelliroute.ticket.service.DepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@CacheConfig(cacheNames = CacheConfig.DEPARTMENT_CACHE)
public class DepartmentServiceImpl 
        extends BaseServiceImpl<DepartmentDto, Department, UUID> 
        implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(
            DepartmentRepository departmentRepository,
            ModelMapper modelMapper) {
        super(
            departmentRepository, 
            modelMapper, 
            Department.class, 
            DepartmentDto.class, 
            "Department"
        );
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public DepartmentDto create(DepartmentDto dto) {
        log.debug("Creating new department: {}", dto.getName());
        if (existsByName(dto.getName())) {
            throw new ResourceAlreadyExistsException("Department", "name", dto.getName());
        }
        return super.create(dto);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'exists:' + #name", unless = "#result == false")
    public boolean existsByName(String name) {
        log.debug("Checking if department exists with name: {}", name);
        return departmentRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'name:' + #name")
    public DepartmentDto findByName(String name) {
        log.debug("Fetching department by name: {}", name);
        return departmentRepository.findByName(name)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "name", name));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'search:' + #query + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<DepartmentDto> search(String query, Pageable pageable) {
        log.debug("Searching departments with query: {}, page: {}, size: {}", 
                query, pageable.getPageNumber(), pageable.getPageSize());
        String searchQuery = "%" + query.toLowerCase() + "%";
        return departmentRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        searchQuery, searchQuery, pageable)
                .map(this::toDto);
    }
    
    @Override
    @CacheEvict(allEntries = true)
    public DepartmentDto update(UUID id, DepartmentDto dto) {
        log.debug("Updating department with id: {}", id);
        return super.update(id, dto);
    }
    
    @Override
    @CacheEvict(allEntries = true)
    public void delete(UUID id) {
        log.debug("Deleting department with id: {}", id);
        super.delete(id);
    }
    
    @Override
    protected String getCacheName() {
        return CacheConfig.DEPARTMENT_CACHE;
    }
}
