package com.example.lostfound.exception;

import com.example.lostfound.common.*;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.validation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<Void> business(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public Result<Void> unauthorized(UnauthorizedException e) {
        return Result.fail(ErrorCode.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public Result<Void> forbidden(ForbiddenException e) {
        return Result.fail(ErrorCode.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> valid(MethodArgumentNotValidException e) {
        return Result.fail(ErrorCode.BAD_REQUEST, e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage).collect(Collectors.joining("; ")));
    }

    @ExceptionHandler({ BindException.class, ConstraintViolationException.class })
    public Result<Void> bind(Exception e) {
        return Result.fail(ErrorCode.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> exception(Exception e) {
        return Result.fail(ErrorCode.SERVER_ERROR, "服务器内部错误: " + e.getMessage());
    }
}
