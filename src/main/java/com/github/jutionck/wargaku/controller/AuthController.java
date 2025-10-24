package com.github.jutionck.wargaku.controller;

import com.github.jutionck.wargaku.dto.request.LoginRequest;
import com.github.jutionck.wargaku.dto.request.RegisterRequest;
import com.github.jutionck.wargaku.service.AuthService;
import com.github.jutionck.wargaku.utils.ResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auths")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> loginHandler(@Valid @RequestBody LoginRequest request) {
        return ResponseUtil.buildSingleResponse(
                HttpStatus.CREATED,
                HttpStatus.CREATED.getReasonPhrase(),
                authService.login(request)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerHandler(@Valid @RequestBody RegisterRequest request) {
        return ResponseUtil.buildSingleResponse(
                HttpStatus.CREATED,
                HttpStatus.CREATED.getReasonPhrase(),
                authService.register(request)
        );
    }
}
