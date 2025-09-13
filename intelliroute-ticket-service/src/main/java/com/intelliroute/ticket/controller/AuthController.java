package com.intelliroute.ticket.controller;

import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.dto.JwtAuthenticationResponse;
import com.intelliroute.common.dto.LoginRequest;
import com.intelliroute.common.dto.TokenRefreshResponse;
import com.intelliroute.common.dto.UserRequestDto;
import com.intelliroute.common.dto.UserResponseDto;
import com.intelliroute.common.exception.BadRequestException;
import com.intelliroute.common.exception.TokenRefreshException;
import com.intelliroute.ticket.security.JwtTokenProvider;
import com.intelliroute.ticket.service.AuthService;
import com.intelliroute.ticket.service.TokenRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controller handling user authentication, registration, and token management.
 * Provides endpoints for login, registration, token refresh, and logout functionality.
 */
@RestController
@RequestMapping(
    value = "/api/v1/auth",
    produces = "application/json"
)
@Tag(
    name = "Authentication", 
    description = """
        ## Authentication API
        
        Handles user authentication, registration, and token management.
        
        ### Authentication Flow
        1. User logs in with credentials to get JWT tokens
        2. Access token is used for API authorization (expires in 1 hour)
        3. Refresh token is stored in HTTP-only cookie (expires in 7 days)
        4. When access token expires, use refresh token to get a new one
        
        ### Security
        - All endpoints are publicly accessible except `/refresh-token` which requires a valid refresh token
        - Passwords must be at least 8 characters long with at least one number and one special character
        """
)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenRefreshService tokenRefreshService;
    private final JwtTokenProvider tokenProvider;

    @PostMapping(
        value = "/login",
        consumes = "application/json"
    )
    @Operation(
        summary = "User login",
        description = """
            Authenticates a user with email/username and password.
            
            On successful authentication:
            - Returns a JWT access token in the response body
            - Sets an HTTP-only cookie with a refresh token
            
            The access token should be included in the `Authorization` header for subsequent requests:
            `Authorization: Bearer {accessToken}`
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Authentication successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = JwtAuthenticationResponse.class),
                examples = @ExampleObject(
                    name = "login_success",
                    value = """
                    {
                      "success": true,
                      "message": "Login successful",
                      "data": {
                        "tokenType": "Bearer",
                        "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwiaWF0IjoxNjUwM...",
                        "expiresIn": 3600
                      }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request format or missing fields",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "success": false,
                      "message": "Invalid email or password"
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<?> authenticateUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Login credentials",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = LoginRequest.class),
                    examples = @ExampleObject(
                        name = "login_example",
                        value = """
                        {
                          "emailOrUsername": "user@example.com",
                          "password": "SecureP@ssw0rd"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody LoginRequest loginRequest) {
        JwtAuthenticationResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createRefreshTokenCookie(response.getRefreshToken()).toString())
                .body(response);
    }

    @PostMapping(
        value = "/refresh-token",
        consumes = "application/json"
    )
    @Operation(
        summary = "Refresh access token",
        description = """
            Generates a new access token using a valid refresh token.
            
            The refresh token should be provided in an HTTP-only cookie named 'refreshToken'.
            The refresh token remains valid for 7 days from the last use.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Token refreshed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = TokenRefreshResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "tokenType": "Bearer",
                      "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwiaWF0IjoxNjUwM...",
                      "expiresIn": 3600
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Refresh token is missing",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid or expired refresh token",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<?> refreshToken(
            @Parameter(hidden = true) // Hide from Swagger UI as it's handled by cookie
            HttpServletRequest request) {
        String refreshToken = getRefreshTokenFromCookies(request);
        
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new BadRequestException("Refresh token is missing");
        }
        
        String newAccessToken = tokenRefreshService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(new TokenRefreshResponse(newAccessToken, refreshToken));
    }

    @PostMapping(
        value = "/logout",
        consumes = "application/json"
    )
    @Operation(
        summary = "User logout",
        description = """
            Logs out the user and invalidates the refresh token.
            
            This endpoint will:
            1. Invalidate the current refresh token
            2. Clear the refresh token cookie
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Logout successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "success": true,
                      "message": "User logged out successfully"
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<?> logoutUser(
            @Parameter(hidden = true) // Hide from Swagger UI as it's handled by cookie
            HttpServletRequest request) {
        String refreshToken = getRefreshTokenFromCookies(request);
        if (refreshToken != null) {
            tokenRefreshService.findByToken(refreshToken)
                    .ifPresent(token -> tokenRefreshService.deleteByUserId(token.getUser().getId()));
        }
        
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .path("/api/v1/auth/refresh-token")
                .maxAge(0)
                .build();
                
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new ApiResponse(true, "User logged out successfully"));
    }

    @PostMapping(
        value = "/register",
        consumes = "application/json"
    )
    @Operation(
        summary = "Register new user",
        description = """
            Creates a new user account with the provided details.
            
            ### Password Requirements:
            - Minimum 8 characters
            - At least one uppercase letter
            - At least one lowercase letter
            - At least one number
            - At least one special character
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "User registered successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "success": true,
                      "message": "User registered successfully",
                      "data": {
                        "id": "550e8400-e29b-41d4-a716-446655440000",
                        "email": "user@example.com",
                        "username": "johndoe",
                        "fullName": "John Doe",
                        "roles": ["ROLE_USER"]
                      }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation error or email/username already in use",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "success": false,
                      "message": "Validation failed",
                      "errors": [
                        {
                          "field": "email",
                          "message": "Email is already in use"
                        },
                        {
                          "field": "password",
                          "message": "Password must be at least 8 characters long"
                        }
                      ]
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<UserResponseDto>> registerUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "User registration details",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserRequestDto.class),
                    examples = @ExampleObject(
                        name = "registration_example",
                        value = """
                        {
                          "email": "user@example.com",
                          "username": "johndoe",
                          "fullName": "John Doe",
                          "password": "SecureP@ssw0rd",
                          "matchingPassword": "SecureP@ssw0rd"
                        }
                        """
                    )
                )
            )
            @Valid @RequestBody UserRequestDto userRequest) {
        UserResponseDto newUser = authService.registerUser(userRequest);
        return ResponseEntity.ok(ApiResponse.success(newUser, "User registered successfully"));
    }
    
    @GetMapping("/check-email")
    @Operation(
        summary = "Check email availability",
        description = "Checks if an email address is available for registration"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Email availability checked",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = {
                    @ExampleObject(
                        name = "email_available",
                        value = """
                        {
                          "success": true,
                          "message": "Email is available",
                          "data": true
                        }
                        """
                    ),
                    @ExampleObject(
                        name = "email_taken",
                        value = """
                        {
                          "success": true,
                          "message": "Email is already in use",
                          "data": false
                        }
                        """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid email format",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @Parameter(
                name = "email",
                description = "Email address to check",
                required = true,
                example = "user@example.com"
            )
            @RequestParam String email) {
        
        boolean available = !authService.isEmailInUse(email);
        return ResponseEntity.ok(ApiResponse.success(available, "Email availability checked"));
    }
    
    @GetMapping("/check-username")
    @Operation(
        summary = "Check username availability",
        description = "Checks if a username is available for registration"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Username availability checked",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = {
                    @ExampleObject(
                        name = "username_available",
                        value = """
                        {
                          "success": true,
                          "message": "Username is available",
                          "data": true
                        }
                        """
                    ),
                    @ExampleObject(
                        name = "username_taken",
                        value = """
                        {
                          "success": true,
                          "message": "Username is already taken",
                          "data": false
                        }
                        """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid username format",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<Boolean>> checkUsernameAvailability(
            @Parameter(
                name = "username",
                description = "Username to check (3-20 alphanumeric characters, underscores and dots allowed)",
                required = true,
                example = "john_doe"
            )
            @RequestParam String username) {
        
        boolean available = !authService.isUsernameTaken(username);
        return ResponseEntity.ok(ApiResponse.success(available, "Username availability checked"));
    }
}
