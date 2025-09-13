package com.intelliroute.common.utils;

import com.intelliroute.common.constants.AppConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PaginationUtils {

    private PaginationUtils() {
        // Private constructor to prevent instantiation
    }

    public static Pageable createPageable(Integer pageNumber, Integer pageSize, String sortBy, String sortDirection) {
        if (pageNumber == null || pageNumber < 0) {
            pageNumber = Integer.parseInt(AppConstants.DEFAULT_PAGE_NUMBER);
        }
        
        if (pageSize == null || pageSize < 1) {
            pageSize = Integer.parseInt(AppConstants.DEFAULT_PAGE_SIZE);
        }
        
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = AppConstants.DEFAULT_SORT_BY;
        }
        
        Sort.Direction direction = Sort.Direction.ASC;
        if (sortDirection != null && sortDirection.equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        }
        
        return PageRequest.of(pageNumber, pageSize, Sort.by(direction, sortBy));
    }
    
    public static Pageable createPageable(Integer pageNumber, Integer pageSize) {
        return createPageable(
            pageNumber, 
            pageSize, 
            AppConstants.DEFAULT_SORT_BY, 
            AppConstants.DEFAULT_SORT_DIRECTION
        );
    }
}
