package com.food.service;

import com.food.dto.EmailDto;
import com.food.dto.UserDto;
import com.food.dto.request.LoginRequest;
import com.food.dto.request.RegisterRequest;
import com.food.dto.response.LoginResponse;
import com.food.dto.response.RegisterResponse;
import com.food.entity.User;
import com.food.enums.ErrorCode;
import com.food.enums.Roles;
import com.food.exception.ExceptionResponse;
import com.food.repository.UserRepository;
import com.food.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {

    UserRepository userRepository;
    ModelMapper modelMapper;
    EmailService emailService;
    TempRegisterService tempRegisterService;

    JwtService jwtService;
    AuthenticationManager authenticationManager;
    PasswordEncoder passwordEncoder;

    public LoginResponse login (LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = (User)authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.refreshToken(user);
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public String refreshToken ( String refreshToken){
        Long id = jwtService.getUserFromToken(refreshToken);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.USER_NOT_FOUND));
        return jwtService.generateAccessToken(user);
    }

    public Map<String, Object> requestRegistration(RegisterRequest request){
        if(request.getEmail() == null || request.getEmail().isEmpty()){
            throw new ExceptionResponse(ErrorCode.EMAIL_EMPTY);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ExceptionResponse(ErrorCode.EMAIL_EXISTED);
        }

        tempRegisterService.save(request);
        emailService.sendOtp(request.getEmail());
        return Map.of("message", "Email is sent",
                "email", request.getEmail());
    }

    public RegisterResponse confirmRegistration(String email, String otp){
        if (!tempRegisterService.exists(email)) {
            throw new ExceptionResponse(ErrorCode.EMAIL_INVALID);
        }
        if (!emailService.verifyOtp(email, otp)) {
            throw new ExceptionResponse(ErrorCode.OTP_INVALID);
        }

        Map<Object, Object> tempData = tempRegisterService.get(email);
        String rawPassword = tempData.get("password").toString(); // LẤY RAW

        User user = new User();
        user.setEmail(email);
        user.setUsername((String) tempData.get("username"));
        user.setPassword(passwordEncoder.encode(rawPassword)); // MỚI ENCODE Ở ĐÂY

        tempRegisterService.delete(email);

        user.setRole(userRepository.count() == 0 ? Roles.ADMIN : Roles.USER);
        userRepository.save(user);
        return modelMapper.map(user, RegisterResponse.class);
    }

    public void resentOtp(String email){
        if (!tempRegisterService.exists(email)) {
            throw new ExceptionResponse(ErrorCode.EMAIL_INVALID);
        }
        emailService.sendOtp(email);
    }


}
