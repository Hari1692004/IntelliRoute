package com.intelliroute.common.enums;

/**
 * Represents the status of a user account in the system.
 */
public enum UserStatus {
    /**
     * User account is active and can access the system
     */
    ACTIVE,
    
    /**
     * User account is inactive (requires admin activation)
     */
    INACTIVE,
    
    /**
     * User account has been suspended by an administrator
     */
    SUSPENDED,
    
    /**
     * User account is pending email verification
     */
    PENDING_VERIFICATION,
    
    /**
     * User account is locked due to too many failed login attempts
     */
    LOCKED,
    
    /**
     * User's password has expired and needs to be changed
     */
    PASSWORD_EXPIRED,
    
    /**
     * User account has been soft-deleted
     */
    DELETED,
    
    /**
     * User account requires additional verification
     */
    VERIFICATION_REQUIRED,
    
    /**
     * User account is pending approval by an administrator
     */
    PENDING_APPROVAL;
    
    /**
     * Checks if the status indicates an active account
     * @return true if the status is ACTIVE
     */
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    /**
     * Checks if the status allows login
     * @return true if login is allowed
     */
    public boolean canLogin() {
        return this == ACTIVE || this == PASSWORD_EXPIRED;
    }
    
    /**
     * Checks if the status is a restricted status
     * @return true if the status is restricted
     */
    public boolean isRestricted() {
        return this == SUSPENDED || this == LOCKED || this == DELETED;
    }
    
    /**
     * Checks if the status is a pending status
     * @return true if the status is pending
     */
    public boolean isPending() {
        return this == PENDING_VERIFICATION || this == PENDING_APPROVAL;
    }
