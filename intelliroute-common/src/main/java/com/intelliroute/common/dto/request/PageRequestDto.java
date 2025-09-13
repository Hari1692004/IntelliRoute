package com.intelliroute.common.dto.request;

import com.intelliroute.common.constants.AppConstants;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springdoc.core.annotations.ParameterObject;

@Data
@ParameterObject
public class PageRequestDto {
    
    @Parameter(description = "Page number (0-based)", example = "0")
    @Min(value = 0, message = "Page number must be greater than or equal to 0")
    private int page = Integer.parseInt(AppConstants.DEFAULT_PAGE_NUMBER);
    
    @Parameter(description = "Number of items per page", example = "10")
    @Min(value = 1, message = "Page size must be greater than 0")
    private int size = Integer.parseInt(AppConstants.DEFAULT_PAGE_SIZE);
    
    @Parameter(description = "Sort by field (default: id)", example = "createdAt")
    private String sortBy = AppConstants.DEFAULT_SORT_BY;
    
    @Parameter(description = "Sort direction (asc or desc)", example = "desc")
    @Pattern(regexp = "asc|desc", flags = Pattern.Flag.CASE_INSENSITIVE, 
            message = "Sort direction must be 'asc' or 'desc'")
    private String sortDirection = AppConstants.DEFAULT_SORT_DIRECTION;
    
    public boolean isAscending() {
        return "asc".equalsIgnoreCase(sortDirection);
    }
}
