package com.food.exception;

import com.food.enums.ErrorCode;
import lombok.Data;

@Data
public class ExceptionResponse extends RuntimeException {
    private ErrorCode errorCode;
    public ExceptionResponse(ErrorCode errorCode){
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
