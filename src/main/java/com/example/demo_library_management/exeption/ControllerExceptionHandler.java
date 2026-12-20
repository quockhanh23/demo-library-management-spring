package com.example.demo_library_management.exeption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;

@Slf4j
@ControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorMessage> notFoundException(NotFoundException exception, WebRequest request) {
        return build(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorMessage> badRequestException(BadRequestException exception, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorMessage> accessDenied(AccessDeniedException exception, WebRequest request) {
        return build(HttpStatus.FORBIDDEN, exception.getMessage(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorMessage> missingParam(MissingServletRequestParameterException exception, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Thiếu tham số: " + exception.getParameterName(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorMessage> wrongParamType(MethodArgumentTypeMismatchException exception, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST,
                "Giá trị không hợp lệ cho tham số '" + exception.getName() + "': " + exception.getValue(), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorMessage> invalidJson(HttpMessageNotReadableException exception, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu JSON gửi lên không hợp lệ", request);
    }

    // Vi phạm ràng buộc DB (ví dụ 2 request cùng lúc tạo trùng email / thể loại / đánh giá)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorMessage> dataConflict(DataIntegrityViolationException exception, WebRequest request) {
        // SQLState 22001: dữ liệu dài hơn độ dài cột -> lỗi của dữ liệu gửi lên, không phải trùng
        if (exception.getMostSpecificCause() instanceof SQLException sqlException
                && "22001".equals(sqlException.getSQLState())) {
            return build(HttpStatus.BAD_REQUEST, "Dữ liệu quá dài, vui lòng rút gọn", request);
        }
        return build(HttpStatus.CONFLICT, "Dữ liệu bị trùng, vui lòng thử lại", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessage> handleUncaughtException(Exception exception, WebRequest request) {
        // Giữ nguyên mã lỗi của Spring (404 sai URL, 405 sai method, ...)
        if (exception instanceof ErrorResponse errorResponse) {
            return build(errorResponse.getStatusCode(), exception.getMessage(), request);
        }
        log.error("Lỗi không mong muốn", exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống", request);
    }

    private ResponseEntity<ErrorMessage> build(HttpStatusCode status, String msg, WebRequest request) {
        ErrorMessage message = new ErrorMessage();
        message.setStatusCode(status.value());
        message.setMessage(msg);
        message.setDescription(request.getDescription(false));
        return new ResponseEntity<>(message, status);
    }
}
