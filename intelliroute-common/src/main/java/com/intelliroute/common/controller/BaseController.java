package com.intelliroute.common.controller;

import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.dto.BaseDto;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.service.BaseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

public abstract class BaseController<D extends BaseDto, ID extends Serializable> {
    
    protected final BaseService<D, ID> service;
    protected final String resourceName;

    protected BaseController(BaseService<D, ID> service, String resourceName) {
        this.service = service;
        this.resourceName = resourceName;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<D>> create(@Valid @RequestBody D dto) {
        D created = service.create(dto);
        return new ResponseEntity<>(
                ApiResponse.success(created, "%s created successfully".formatted(resourceName)),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<D>> getById(@PathVariable ID id) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.getById(id),
                        "%s retrieved successfully".formatted(resourceName)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<D>> update(
            @PathVariable ID id,
            @Valid @RequestBody D dto
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.update(id, dto),
                        "%s updated successfully".formatted(resourceName)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable ID id) {
        if (!service.exists(id)) {
            throw new ResourceNotFoundException(resourceName, "id", id.toString());
        }
        service.delete(id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        null,
                        "%s deleted successfully".formatted(resourceName)
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<D>>> getAll(Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.getAll(pageable),
                        "%s list retrieved successfully".formatted(resourceName)
                )
        );
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<D>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.getAll(),
                        "All %s retrieved successfully".formatted(resourceName)
                )
        );
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<ApiResponse<Boolean>> exists(@PathVariable ID id) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.exists(id),
                        "%s existence checked".formatted(resourceName)
                )
        );
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> count() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        service.count(),
                        "Total %s count".formatted(resourceName)
                )
        );
    }
}
