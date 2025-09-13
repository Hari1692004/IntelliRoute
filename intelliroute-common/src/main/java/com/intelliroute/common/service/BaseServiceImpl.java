package com.intelliroute.common.service;

import com.intelliroute.common.dto.BaseDto;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.BaseEntity;
import com.intelliroute.common.repository.BaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public abstract class BaseServiceImpl<D extends BaseDto, E extends BaseEntity, ID extends Serializable> 
        implements BaseService<D, E, ID> {

    protected abstract String getCacheName();

    protected final BaseRepository<E> repository;
    protected final ModelMapper modelMapper;
    private final Class<E> entityClass;
    private final Class<D> dtoClass;
    private final String resourceName;

    protected BaseServiceImpl(
            BaseRepository<E> repository, 
            ModelMapper modelMapper,
            Class<E> entityClass,
            Class<D> dtoClass,
            String resourceName) {
        this.repository = repository;
        this.modelMapper = modelMapper;
        this.entityClass = entityClass;
        this.dtoClass = dtoClass;
        this.resourceName = resourceName;
    }

    @Override
    @Transactional
    @CachePut(key = "#result.id", cacheNames = "#{target.getCacheName()}")
    public D create(D dto) {
        log.debug("Creating new {}: {}", getResourceName(), dto);
        E entity = toEntity(dto);
        E savedEntity = repository.save(entity);
        return toDto(savedEntity);
    }

    @Override
    @Transactional
    @CachePut(key = "#id", cacheNames = "#{target.getCacheName()}")
    public D update(ID id, D dto) {
        log.debug("Updating {} with id: {}", getResourceName(), id);
        E existingEntity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        resourceName, "id", id.toString()));
        
        modelMapper.map(dto, existingEntity);
        E updatedEntity = repository.save(existingEntity);
        return toDto(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "#id", cacheNames = "#{target.getCacheName()}")
    public D findById(ID id) {
        log.debug("Fetching {} with id: {}", getResourceName(), id);
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(getResourceName(), "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public D getById(ID id) {
        return findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<D> getAll(Pageable pageable) {
        return toDtoPage(repository.findAll(pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public List<D> getAll() {
        return toDtoList(repository.findAll());
    }

    @Override
    @Transactional
    @CacheEvict(key = "#id", cacheNames = "#{target.getCacheName()}")
    public void delete(ID id) {
        log.debug("Deleting {} with id: {}", getResourceName(), id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(getResourceName(), "id", id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(ID id) {
        return repository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    @Override
    public E toEntity(D dto) {
        return dto != null ? modelMapper.map(dto, entityClass) : null;
    }

    @Override
    protected D toDto(E entity) {
        if (entity == null) {
            return null;
        }
        return modelMapper.map(entity, dtoClass);
    }

    @Override
    public Page<D> toDtoPage(Page<E> entityPage) {
        return entityPage.map(this::toDto);
    }

    @Override
    public List<D> toDtoList(Iterable<E> entities) {
        return ((List<E>) entities).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
