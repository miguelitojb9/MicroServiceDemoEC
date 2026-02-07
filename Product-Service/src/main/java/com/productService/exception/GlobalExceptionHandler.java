package com.productService.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error interno. Por favor, contacte al soporte.";
    private static final String ERROR_ID_PREFIX = "ERR-";

    /**
     * Genera un ID único para cada error para facilitar tracking
     */
    private String generateErrorId() {
        return ERROR_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Construye una respuesta de error estandarizada
     */
    private ErrorResponse buildErrorResponse(HttpStatus status, String error, String message,
                                             String path, Map<String, Object> details) {
        String errorId = generateErrorId();

        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(path)
                .errorId(errorId)
                .details(details)
                .build();
    }

    // ========== 400 BAD REQUEST ERRORS ==========

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null
                                ? fieldError.getDefaultMessage()
                                : "Error de validación",
                        (existing, replacement) -> existing + "; " + replacement
                ));

        Map<String, Object> details = new HashMap<>();
        details.put("fieldErrors", fieldErrors);
        details.put("objectName", ex.getBindingResult().getObjectName());
        details.put("totalErrors", ex.getBindingResult().getErrorCount());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validación fallida",
                "Hay errores en los datos enviados",
                request.getRequestURI(),
                details
        );

        log.warn("Validación fallida - URI: {}, Errores: {}",
                request.getRequestURI(), fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        String message = "Error en el formato JSON de la solicitud";
        Map<String, Object> details = new HashMap<>();

        // Detectar tipos específicos de errores JSON
        Throwable rootCause = ex.getRootCause();

        if (rootCause instanceof MismatchedInputException mismatchedInput) {
            message = extractMismatchedInputMessage(mismatchedInput);
            details.put("expectedType", mismatchedInput.getTargetType().getSimpleName());
            details.put("path", mismatchedInput.getPathReference());
        } else if (rootCause instanceof InvalidFormatException invalidFormat) {
            message = String.format("Valor '%s' no es válido para el campo '%s'. Se esperaba: %s",
                    invalidFormat.getValue(),
                    invalidFormat.getPath().get(invalidFormat.getPath().size() - 1).getFieldName(),
                    invalidFormat.getTargetType().getSimpleName());
            details.put("value", invalidFormat.getValue());
            details.put("targetType", invalidFormat.getTargetType().getSimpleName());
        } else if (rootCause instanceof UnrecognizedPropertyException unrecognized) {
            message = String.format("Propiedad desconocida: '%s'", unrecognized.getPropertyName());
            details.put("unknownProperty", unrecognized.getPropertyName());
            details.put("knownProperties", unrecognized.getKnownPropertyIds());
        } else if (rootCause instanceof JsonParseException) {
            message = "JSON mal formado. Verifique la sintaxis.";
            details.put("hint", "Asegúrese de que todos los corchetes y comillas estén correctamente cerrados.");
        } else if (ex.getMessage().contains("additionalImages")) {
            message = "El campo 'additionalImages' debe ser un array. Ejemplo: [\"img1.jpg\", \"img2.jpg\"]";
            details.put("example", "{\"additionalImages\": [\"url1.jpg\", \"url2.jpg\"]}");
        }

        ErrorResponse error = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Error en formato de solicitud",
                message,
                request.getRequestURI(),
                details
        );

        log.warn("Error de parseo JSON - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    private String extractMismatchedInputMessage(MismatchedInputException ex) {
        if (ex.getTargetType() != null && ex.getTargetType().equals(java.util.List.class)) {
            return "Se esperaba un array (lista) pero se recibió otro tipo de dato. " +
                    "Asegúrese de usar corchetes [] para arrays.";
        }

        if (ex.getMessage() != null && ex.getMessage().contains("no String-argument constructor")) {
            return "No se puede convertir un string a un objeto complejo. " +
                    "Verifique los tipos de datos enviados.";
        }

        return "Tipo de dato incorrecto en la solicitud.";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {

        Map<String, String> violations = ex.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                ));

        Map<String, Object> details = new HashMap<>();
        details.put("violations", violations);

        ErrorResponse error = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Violación de restricciones",
                "Los datos no cumplen con las restricciones de validación",
                request.getRequestURI(),
                details
        );

        log.warn("Violación de constraints - URI: {}, Violaciones: {}",
                request.getRequestURI(), violations);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("parameterName", ex.getParameterName());
        details.put("parameterType", ex.getParameterType());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Parámetro requerido faltante",
                String.format("El parámetro '%s' es requerido", ex.getParameterName()),
                request.getRequestURI(),
                details
        );

        log.warn("Parámetro faltante - URI: {}, Parámetro: {}",
                request.getRequestURI(), ex.getParameterName());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("parameterName", ex.getName());
        details.put("expectedType", ex.getRequiredType() != null ?
                ex.getRequiredType().getSimpleName() : "Desconocido");
        details.put("actualValue", ex.getValue());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Tipo de parámetro incorrecto",
                String.format("El parámetro '%s' debe ser de tipo %s",
                        ex.getName(), ex.getRequiredType().getSimpleName()),
                request.getRequestURI(),
                details
        );

        log.warn("Tipo de parámetro incorrecto - URI: {}, Parámetro: {}, Valor: {}",
                request.getRequestURI(), ex.getName(), ex.getValue());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // ========== 401/403 AUTHENTICATION/AUTHORIZATION ERRORS ==========

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("authenticationError", ex.getClass().getSimpleName());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Error de autenticación",
                "Credenciales inválidas o sesión expirada",
                request.getRequestURI(),
                details
        );

        log.warn("Error de autenticación - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
            BadCredentialsException ex, HttpServletRequest request) {

        ErrorResponse error = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas",
                "Usuario o contraseña incorrectos",
                request.getRequestURI(),
                new HashMap<>()
        );

        log.warn("Credenciales inválidas - URI: {}", request.getRequestURI());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {

        ErrorResponse error = buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                "No tiene permisos para acceder a este recurso",
                request.getRequestURI(),
                new HashMap<>()
        );

        log.warn("Acceso denegado - URI: {}, Usuario: {}, Error: {}",
                request.getRequestURI(),
                request.getRemoteUser(),
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    // ========== 404 NOT FOUND ERRORS ==========

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        if (ex.getResourceName() != null && ex.getIdentifier() != null) {
            details.put("resource", ex.getResourceName());
            details.put("identifier", ex.getIdentifier());
        }

        ErrorResponse error = buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                ex.getMessage(),
                request.getRequestURI(),
                details
        );

        log.warn("Recurso no encontrado - URI: {}, Recurso: {}, ID: {}",
                request.getRequestURI(),
                ex.getResourceName(),
                ex.getIdentifier());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // ========== 405/415 HTTP METHOD/MEDIA TYPE ERRORS ==========

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("methodUsed", ex.getMethod());
        details.put("supportedMethods", ex.getSupportedMethods());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método HTTP no permitido",
                String.format("Método '%s' no está permitido para este endpoint", ex.getMethod()),
                request.getRequestURI(),
                details
        );

        log.warn("Método no permitido - URI: {}, Método: {}, Permitidos: {}",
                request.getRequestURI(),
                ex.getMethod(),
                ex.getSupportedMethods());

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupportedException(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("contentType", ex.getContentType());
        details.put("supportedTypes", ex.getSupportedMediaTypes());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Tipo de contenido no soportado",
                "El tipo de contenido de la solicitud no es compatible",
                request.getRequestURI(),
                details
        );

        log.warn("Media type no soportado - URI: {}, Content-Type: {}, Soportedos: {}",
                request.getRequestURI(),
                ex.getContentType(),
                ex.getSupportedMediaTypes());

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(error);
    }

    // ========== 409 CONFLICT ERRORS ==========

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String message = "Violación de integridad de datos";
        Map<String, Object> details = new HashMap<>();

        Throwable rootCause = ex.getRootCause();
        if (rootCause != null) {
            String rootMessage = rootCause.getMessage();
            if (rootMessage.contains("duplicate key") || rootMessage.contains("Unique constraint")) {
                message = "El recurso ya existe";
                details.put("constraint", "UNIQUE_CONSTRAINT_VIOLATION");
            } else if (rootMessage.contains("foreign key constraint")) {
                message = "Violación de clave foránea";
                details.put("constraint", "FOREIGN_KEY_VIOLATION");
            }
            details.put("databaseError", rootMessage);
        }

        ErrorResponse error = buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflicto de datos",
                message,
                request.getRequestURI(),
                details
        );

        log.error("Violación de integridad de datos - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLockingFailureException(
            ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("entity", ex.getPersistentClassName());
        details.put("identifier", ex.getIdentifier());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflicto de concurrencia",
                "El recurso fue modificado por otro usuario. Por favor, refresque e intente nuevamente.",
                request.getRequestURI(),
                details
        );

        log.warn("Conflicto de concurrencia - URI: {}, Entidad: {}, ID: {}",
                request.getRequestURI(),
                ex.getPersistentClassName(),
                ex.getIdentifier());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // ========== 413 PAYLOAD TOO LARGE ==========

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("maxSize", ex.getMaxUploadSize());
        details.put("maxSizeMB", ex.getMaxUploadSize() / (1024 * 1024) + " MB");

        ErrorResponse error = buildErrorResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Archivo demasiado grande",
                "El archivo excede el tamaño máximo permitido",
                request.getRequestURI(),
                details
        );

        log.warn("Archivo demasiado grande - URI: {}, Tamaño máximo: {} bytes",
                request.getRequestURI(), ex.getMaxUploadSize());

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(error);
    }

    // ========== 422 UNPROCESSABLE ENTITY ==========

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        if (ex.getFieldName() != null) {
            details.put("field", ex.getFieldName());
        }
        if (ex.getRejectedValue() != null) {
            details.put("rejectedValue", ex.getRejectedValue());
        }

        ErrorResponse error = buildErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Validación de negocio fallida",
                ex.getMessage(),
                request.getRequestURI(),
                details
        );

        log.warn("Validación de negocio fallida - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        ErrorResponse error = buildErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Argumento inválido",
                ex.getMessage(),
                request.getRequestURI(),
                new HashMap<>()
        );

        log.warn("Argumento inválido - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    // ========== 500 INTERNAL SERVER ERROR ==========

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(
            DataAccessException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("databaseError", ex.getMostSpecificCause().getMessage());

        ErrorResponse error = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error de acceso a datos",
                "Ocurrió un error al acceder a la base de datos",
                request.getRequestURI(),
                details
        );

        log.error("Error de acceso a datos - URI: {}, Error: {}",
                request.getRequestURI(), ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException ex, HttpServletRequest request) {

        Map<String, Object> details = new HashMap<>();
        details.put("reason", ex.getReason());
        details.put("statusCode", ex.getStatusCode().value());

        ErrorResponse error = buildErrorResponse(
                (HttpStatus) ex.getStatusCode(),
                ex.getReason() != null ? ex.getReason() : "Error",
                ex.getMessage(),
                request.getRequestURI(),
                details
        );

        log.warn("ResponseStatusException - URI: {}, Status: {}, Reason: {}",
                request.getRequestURI(), ex.getStatusCode(), ex.getReason());

        return ResponseEntity.status(ex.getStatusCode()).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        String errorId = generateErrorId();
        Map<String, Object> details = new HashMap<>();
        details.put("errorId", errorId);
        details.put("exceptionType", ex.getClass().getName());

        // Solo en desarrollo mostrar stack trace
        if (isDevelopmentEnvironment()) {
            details.put("stackTrace", extractRelevantStackTrace(ex));
        }

        ErrorResponse error = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                INTERNAL_ERROR_MESSAGE,
                request.getRequestURI(),
                details
        );

        // Log completo del error con contexto
        log.error("""
                ⚠️ ERROR NO MANEJADO - ID: {}
                URI: {}
                Método: {}
                IP: {}
                User-Agent: {}
                Error: {}
                """,
                errorId,
                request.getRequestURI(),
                request.getMethod(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent"),
                ex.getMessage(),
                ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // ========== UTILITY METHODS ==========

    private boolean isDevelopmentEnvironment() {
        String env = System.getProperty("spring.profiles.active", "");
        return "dev".equals(env) || "development".equals(env);
    }

    private String[] extractRelevantStackTrace(Exception ex) {
        return java.util.Arrays.stream(ex.getStackTrace())
                .limit(10) // Solo primeros 10 elementos para no hacer el payload muy grande
                .map(StackTraceElement::toString)
                .toArray(String[]::new);
    }

    // Handler para excepciones no manejadas explícitamente
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleThrowable(
            Throwable ex, HttpServletRequest request) {

        log.error("ERROR CRÍTICO NO MANEJADO: ", ex);

        ErrorResponse error = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error crítico del sistema",
                INTERNAL_ERROR_MESSAGE,
                request.getRequestURI(),
                Map.of("errorId", generateErrorId())
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}