package com.javahire.api;

import com.javahire.domain.User;
import com.javahire.dto.PortalDtos.RegisterRequest;
import com.javahire.dto.PortalDtos.UserProfileDto;
import com.javahire.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication & Profile")
public class AuthApiController {

    private final UserService userService;

    public AuthApiController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new job seeker or recruiter account")
    public UserProfileDto register(@Valid @RequestBody RegisterRequest request) {
        User created = userService.register(request);
        return UserProfileDto.from(created);
    }

    @GetMapping("/me")
    @Operation(summary = "Get the currently authenticated user profile")
    public UserProfileDto me(Authentication auth) {
        return UserProfileDto.from(userService.getByEmail(auth.getName()));
    }
}
