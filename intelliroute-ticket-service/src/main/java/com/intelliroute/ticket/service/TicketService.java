package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.service.BaseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TicketService extends BaseService<TicketDto, UUID> {
    Page<TicketDto> findByStatus(String status, Pageable pageable);
    Page<TicketDto> findByPriority(String priority, Pageable pageable);
    Page<TicketDto> findByAssignedTo(UUID userId, Pageable pageable);
    Page<TicketDto> findByCreatedBy(UUID userId, Pageable pageable);
    Page<TicketDto> findByDepartment(UUID departmentId, Pageable pageable);
    Page<TicketDto> search(String query, Pageable pageable);
    TicketDto updateStatus(UUID ticketId, String status, String comment);
    TicketDto assignToDepartment(UUID ticketId, UUID departmentId, String comment);
    TicketDto assignToUser(UUID ticketId, UUID userId, String comment);
}
