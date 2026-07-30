package com.portfolio.fundoffice.web;

import com.portfolio.fundoffice.config.JwtTokenProvider;
import com.portfolio.fundoffice.repository.OperatorRepository;
import com.portfolio.fundoffice.web.dto.Dtos.LoginRequest;
import com.portfolio.fundoffice.web.dto.Dtos.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final OperatorRepository operatorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthController(OperatorRepository operatorRepository, PasswordEncoder passwordEncoder,
                          JwtTokenProvider tokenProvider) {
        this.operatorRepository = operatorRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    /** 운영자 로그인 — V2 시드 계정: admin/admin1234!, oper/oper1234!, super/super1234! */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        var operator = operatorRepository.findByLoginId(request.loginId())
                .filter(op -> passwordEncoder.matches(request.password(), op.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다"));
        String token = tokenProvider.issue(operator.getLoginId(), operator.getRoleCode());
        return new LoginResponse(token, operator.getOperatorName(), operator.getRoleCode());
    }
}
