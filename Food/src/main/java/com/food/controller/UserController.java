package com.food.controller;

import com.food.dto.UserDto;
import com.food.dto.request.UpdateUserRequest;
import com.food.dto.response.ApiResponse;
import com.food.entity.User;
import com.food.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserDto> getMyProfile() {
        return ApiResponse.<UserDto>builder()
                .result(userService.getProfile())
                .build();
    }

    @PutMapping("/me")
    public ApiResponse<UserDto> updateMyProfile(@Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.<UserDto>builder()
                .result(userService.updateProfile(request))
                .build();
    }

    @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> updateAvatar(@RequestParam("avatar") MultipartFile avatar) throws IOException {
        return ApiResponse.<String>builder()
                .result(userService.updateAvatar(avatar))
                .build();
    }

    /**
     * Admin
     */
    @GetMapping("/email")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<User> getUserByEmail(@RequestParam String email) {
        return ApiResponse.<User>builder()
                .result(userService.getUserByEmail(email))
                .build();
    }

    @PatchMapping("/update/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<User> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) throws IOException {
        return ApiResponse.<User>builder()
                .result(userService.updateUser(userId, request))
                .build();
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteUser(@PathVariable Long userId) throws IOException {
        userService.deleteUser(userId);
        return ApiResponse.<Void>builder()
                .message("User deleted successfully")
                .build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<User>> getAllUsers(
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "userId") String sortBy) {


//        List<Page<User> users = userService.getAll(pageNo, pageSize, sortBy);
//        Page<UserDto> userDtos = users.map(user -> userService.modelMapper.map(user, UserDto.class));

        return ApiResponse.<List<User>>builder()
                .result(userService.getAll(pageNo, pageSize, sortBy))
                .build();
    }
}