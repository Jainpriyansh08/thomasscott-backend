package com.thomasscott.catalogue.marketplace.services.impl;

import com.thomasscott.catalogue.marketplace.dtos.ListingAuditDTO;
import com.thomasscott.catalogue.marketplace.entities.ListingAudit;
import com.thomasscott.catalogue.marketplace.repositories.ListingAuditRepository;
import com.thomasscott.catalogue.marketplace.services.ListingAuditService;
import com.thomasscott.catalogue.security.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListingAuditServiceImpl implements ListingAuditService {
    
    private final ListingAuditRepository auditRepository;
    
    @Override
    @Transactional(readOnly = true)
    public List<ListingAuditDTO> getAuditHistory(String listingId) {
        log.debug("Getting audit history for listing: {}", listingId);
        List<ListingAudit> auditLogs = auditRepository.findByListing_ListingIdOrderByChangedAtDesc(listingId);
        return auditLogs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ListingAuditDTO> getAuditHistoryByUser(String userId) {
        log.debug("Getting audit history for user: {}", userId);
        List<ListingAudit> auditLogs = auditRepository.findByAssignedTo_UserIdOrderByChangedAtDesc(userId);
        return auditLogs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private ListingAuditDTO convertToDTO(ListingAudit auditLog) {
        ListingAuditDTO dto = new ListingAuditDTO();
        dto.setId(auditLog.getId());
        dto.setListingId(auditLog.getListing().getListingId());
        // Get listing name from the associated folder
        dto.setListingName(auditLog.getListing().getFolder() != null ? 
                          auditLog.getListing().getFolder().getName() : 
                          "Unknown");
        dto.setOldStatus(auditLog.getOldStatus());
        dto.setNewStatus(auditLog.getNewStatus());
        dto.setChangedAt(auditLog.getChangedAt());
        
        if (auditLog.getAssignedTo() != null) {
            dto.setAssignedTo(convertUserToDTO(auditLog.getAssignedTo()));
        }
        
        if (auditLog.getAssignedBy() != null) {
            dto.setAssignedBy(convertUserToDTO(auditLog.getAssignedBy()));
        }
        
        return dto;
    }
    
    private ListingAuditDTO.UserDTO convertUserToDTO(User user) {
        return new ListingAuditDTO.UserDTO(user.getUserId(), user.getName());
    }
} 