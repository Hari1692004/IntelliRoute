package com.intelliroute.common.service;

import com.intelliroute.common.dto.BaseDto;
import com.intelliroute.common.model.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public interface BaseService<D extends BaseDto, E extends BaseEntity, ID extends Serializable> {
    
    D create(D dto);
    
    D update(ID id, D dto);
    
    D getById(ID id);
    
    Page<D> getAll(Pageable pageable);
    
    List<D> getAll();
    
    void delete(ID id);
    
    boolean exists(ID id);
    
    long count();
    
    E toEntity(D dto);
    
    D toDto(E entity);
    
    Page<D> toDtoPage(Page<E> entityPage);
    
    List<D> toDtoList(Iterable<E> entities);
}
