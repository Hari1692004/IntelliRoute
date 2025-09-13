package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.dto.UserDto;
import com.intelliroute.common.exception.ResourceAlreadyExistsException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;
import com.intelliroute.ticket.config.CacheConfig;
import com.intelliroute.ticket.repository.DepartmentRepository;
import com.intelliroute.ticket.repository.UserRepository;
import com.intelliroute.ticket.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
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
@org.springframework.cache.annotation.CacheConfig(cacheNames = CacheConfig.USER_CACHE)
public class UserServiceImpl 
        extends BaseServiceImpl<UserDto, User, UUID> 
        implements UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public UserServiceImpl(
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            ModelMapper modelMapper) {
        super(
            userRepository, 
            modelMapper, 
            User.class, 
            UserDto.class, 
            "User"
        );
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    @CachePut(key = "#result.id", cacheNames = "#{target.getCacheName()}")
    public UserDto create(UserDto dto) {
        log.debug("Creating new user with email: {}", dto.getEmail());
        if (existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("User", "email", dto.getEmail());
        }
        if (existsByEmployeeId(dto.getEmployeeId())) {
            throw new ResourceAlreadyExistsException("User", "employeeId", dto.getEmployeeId());
        }
        
        // Handle department assignment if provided
        if (dto.getDepartment() != null && dto.getDepartment().getId() != null) {
            Department department = departmentRepository.findById(UUID.fromString(dto.getDepartment().getId()))
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department", "id", dto.getDepartment().getId()));
            dto.setDepartment(DepartmentDto.fromEntity(department));
        }
        
        return super.create(dto);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'exists:email:' + #email", unless = "#result == false")
    public boolean existsByEmail(String email) {
        log.debug("Checking if user exists with email: {}", email);
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'exists:employeeId:' + #employeeId", unless = "#result == false")
    public boolean existsByEmployeeId(String employeeId) {
        log.debug("Checking if user exists with employee ID: {}", employeeId);
        return userRepository.existsByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'email:' + #email")
    public UserDto findByEmail(String email) {
        log.debug("Fetching user by email: {}", email);
        return userRepository.findByEmail(email)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'employeeId:' + #employeeId")
    public UserDto findByEmployeeId(String employeeId) {
        log.debug("Fetching user by employee ID: {}", employeeId);
        return userRepository.findByEmployeeId(employeeId)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'dept:' + #departmentId + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<UserDto> findByDepartmentId(UUID departmentId, Pageable pageable) {
        log.debug("Fetching users by department ID: {}, page: {}, size: {}", 
                departmentId, pageable.getPageNumber(), pageable.getPageSize());
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department", "id", departmentId.toString());
        }
        
        return userRepository.findByDepartmentId(departmentId, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'search:' + #query + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<UserDto> search(String query, Pageable pageable) {
        log.debug("Searching users with query: {}, page: {}, size: {}", 
                query, pageable.getPageNumber(), pageable.getPageSize());
        String searchQuery = "%" + query.toLowerCase() + "%";
        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                searchQuery, searchQuery, searchQuery, pageable)
                .map(this::toDto);
    }
    
    @Override
    @CacheEvict(allEntries = true)
    public UserDto update(UUID id, UserDto dto) {
        log.debug("Updating user with id: {}", id);
        return super.update(id, dto);
    }
    
    @Override
    @CacheEvict(allEntries = true)
    public void delete(UUID id) {
        log.debug("Deleting user with id: {}", id);
        super.delete(id);
    }
    
    @Override
    protected String getCacheName() {
        return CacheConfig.USER_CACHE;
    }
}
