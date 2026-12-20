package com.example.nailstudio.exception;

import com.example.nailstudio.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：HTTP 状态码跟业务异常走（默认 400）
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        HttpStatus status = e.getStatus() != null ? e.getStatus() : HttpStatus.BAD_REQUEST;
        Result<Void> body = new Result<>(status.value(), e.getMessage(), null);
        return ResponseEntity.status(status).body(body);
    }

    /**
     * 参数校验失败：HTTP 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValid(MethodArgumentNotValidException e) {
        List<String> msgs = e.getBindingResult().getFieldErrors()
                .stream().map(FieldError::getDefaultMessage).toList();
        String msg = String.join("；", msgs);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Result<>(HttpStatus.BAD_REQUEST.value(), msg, null));
    }

    /**
     * 唯一约束冲突：HTTP 409
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("唯一约束冲突：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new Result<>(HttpStatus.CONFLICT.value(), "数据已存在，请勿重复提交", null));
    }

    /**
     * 请求参数类型不对（例如日期写成 abc）：HTTP 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Result<>(HttpStatus.BAD_REQUEST.value(), "参数格式错误：" + e.getName(), null));
    }

    /**
     * 未知异常：HTTP 500，详细信息只进日志，不返回给前端
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("系统异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Result<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统错误，请联系管理员", null));
    }

    /**
     * 资源不存在：HTTP 404
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNotFound(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new Result<>(HttpStatus.NOT_FOUND.value(), "页面不存在", null));
    }
}
