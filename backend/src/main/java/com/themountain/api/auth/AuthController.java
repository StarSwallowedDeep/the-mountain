package com.themountain.api.auth;

import com.themountain.api.dto.auth.LoginRequest;
import com.themountain.api.dto.auth.SignupRequest;
import com.themountain.api.dto.auth.UpdatePasswordRequest;
import com.themountain.api.dto.auth.UpdateProfileRequest;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 회원 인증·계정 API.
 * 오류 응답(400/401/404)은 AuthService가 던진 예외를 GlobalExceptionHandler가 변환한다.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtAuthHelper jwtAuthHelper;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest req) {
        authService.signup(req);
        return ResponseEntity.ok(Map.of("message", "회원가입이 완료되었습니다."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw BusinessRuleException.unauthorized("인증이 필요합니다.");
        }
        return ResponseEntity.ok(authService.me(authHeader.substring(7)));
    }

    @PostMapping("/admin-login")
    public ResponseEntity<?> adminLogin(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.adminLogin(req));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody UpdateProfileRequest req) {
        authService.updateProfile(jwtAuthHelper.requireCustomerId(authHeader), req);
        return ResponseEntity.ok(Map.of("message", "프로필이 수정되었습니다."));
    }

    @PutMapping("/password")
    public ResponseEntity<?> updatePassword(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody UpdatePasswordRequest req) {
        authService.updatePassword(jwtAuthHelper.requireCustomerId(authHeader), req);
        return ResponseEntity.ok(Map.of("message", "비밀번호가 변경되었습니다."));
    }

    @DeleteMapping("/account")
    public ResponseEntity<?> withdraw(@RequestHeader("Authorization") String authHeader) {
        authService.withdraw(jwtAuthHelper.requireCustomerId(authHeader));
        return ResponseEntity.ok(Map.of("message", "회원탈퇴가 완료되었습니다."));
    }
}
