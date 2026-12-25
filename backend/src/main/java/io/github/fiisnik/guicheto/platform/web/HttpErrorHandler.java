package io.github.fiisnik.guicheto.platform.web;

import io.github.fiisnik.guicheto.shared.BusinessException;
import java.util.LinkedHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
class HttpErrorHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ResponseEntity<ProblemDetail> handleBusiness(BusinessException exception) {
        return switch (exception.getKind()) {
            case INVALID_REQUEST ->
                ResponseEntity.badRequest()
                        .body(problem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage()));
            case LOGIN_REFUSED -> unauthorized("Login refused", exception.getMessage());
        };
    }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException exception) {
        return unauthorized("Login required", "This address requires a valid login.");
    }

    @ExceptionHandler
    ProblemDetail handleAccessDenied(AccessDeniedException exception) {
        return problem(HttpStatus.FORBIDDEN, "Access denied", "This address is not accessible.");
    }

    @ExceptionHandler
    ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        return problemFor(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var fields = new LinkedHashMap<String, String>();
        exception.getFieldErrors().forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        var problem = problemFor(status);
        problem.setProperty("fields", fields);
        return new ResponseEntity<>(problem, headers, status);
    }

    // Spring's own messages sometimes carry technical details.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Unexpected error", exception);
        }
        return new ResponseEntity<>(problemFor(status), headers, status);
    }

    private static ResponseEntity<ProblemDetail> unauthorized(String title, String detail) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .body(problem(HttpStatus.UNAUTHORIZED, title, detail));
    }

    private static ProblemDetail problemFor(HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return problem(status, "Internal error", "Something went wrong. The request can be sent again later.");
        }
        return switch (status.value()) {
            case 400 -> problem(status, "Invalid request", "The request is incomplete or malformed.");
            case 404 -> problem(status, "Not found", "This address does not exist.");
            default -> problem(status, "Request refused", "This request is not supported.");
        };
    }

    private static ProblemDetail problem(HttpStatusCode status, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
