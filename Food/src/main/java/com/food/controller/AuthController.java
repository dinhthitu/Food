package com.food.controller;

import com.food.dto.request.LoginRequest;
import com.food.dto.request.RegisterRequest;
import com.food.dto.response.ApiResponse;
import com.food.dto.response.LoginResponse;
import com.food.dto.response.RegisterResponse;
import com.food.service.AuthService;
import com.food.service.EmailService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {

     AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Map<String, Object> > requestRegistration (@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.<Map<String, Object> >builder()
                .result(authService.requestRegistration(request))
                .build();
    }

    @PostMapping("/otp")
    public ApiResponse<RegisterResponse> confirmRegistration(@RequestParam String email, @RequestParam String otp) {
        return ApiResponse.<RegisterResponse>builder()
                .result(authService.confirmRegistration(email, otp))
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        LoginResponse tokens = authService.login(request);
        Cookie cookie = new Cookie("refreshToken", tokens.getRefreshToken());
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return ApiResponse.<LoginResponse>builder()
                .result(LoginResponse.builder()
                        .accessToken(tokens.getAccessToken())
                        .build()).build();


    }

    @PostMapping("/refreshToken")
    public ApiResponse<String> refreshToken(HttpServletRequest request){
        String refreshToken = Arrays.stream(request.getCookies())
                .filter(cookie -> "refreshToken".equals(cookie.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new AuthenticationServiceException("Refresh token not found inside the Cookies"));
        return ApiResponse.<String>builder()
                .result(authService.refreshToken(refreshToken))
                .build();
    }

    @PostMapping("/resend-otp")
    public ApiResponse<Void> resentOtp(@RequestParam String email){
        authService.resentOtp(email);
        return ApiResponse.<Void>builder()
                .build();
    }

}
