package com.food.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    USER_NOT_FOUND("User not found", HttpStatus.BAD_REQUEST),
    EMAIL_EMPTY("Email cannot be empty", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED("Email existed", HttpStatus.FOUND),
    EMAIL_INVALID("Email is invalid", HttpStatus.BAD_REQUEST),
    OTP_INVALID("OTP is invalid. Please try again", HttpStatus.BAD_REQUEST),
    CATEGORY_NOT_FOUND("Category not found", HttpStatus.BAD_REQUEST),
    RECIPE_NOT_FOUND("Recipe not found", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED("You are not allowed to access", HttpStatus.UNAUTHORIZED),

    DUPLICATE_RECIPE("Recipe already has", HttpStatus.FOUND),
    WISHLIST_NOT_FOUND("Wishlist not found", HttpStatus.BAD_REQUEST),


    ;

     ErrorCode(String message, HttpStatusCode statusCode ){

        this.message = message;
        this.statusCode = statusCode;
    }

    private final String message;
    private final HttpStatusCode statusCode;


}

