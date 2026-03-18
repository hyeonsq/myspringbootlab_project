package com.rookies5.myspringbootlab.exception.advice;

import com.rookies5.myspringbootlab.exception.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DefaultExceptionAdvice {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject> handleBusinessException(BusinessException e) {
        ErrorObject error = new ErrorObject();

        error.setStatusCode(e.getHttpStatus().value());
        error.setMessage(e.getMessage());

        return new ResponseEntity<>(error, e.getHttpStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorObject> handleGeneralException(Exception e) {
        ErrorObject error = new ErrorObject();
        error.setStatusCode(500);
        error.setMessage("서버 내부 오류가 발생했습니다: " + e.getMessage());

        return ResponseEntity.internalServerError().body(error);
    }
}