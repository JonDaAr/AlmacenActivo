package app.almacen.api;

import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {
    private ResponseEntity<ErrorApi> responder(HttpStatus status, String message,
                                                 Map<String, List<String>> fields) {
        return ResponseEntity.status(status).body(new ErrorApi(Instant.now(), status.value(),
                status.getReasonPhrase(), message, fields));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException e) {
        Map<String, List<String>> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f ->
                fields.computeIfAbsent(f.getField(), key -> new ArrayList<>()).add(f.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Revisá los campos indicados.", fields);
    }

    @ExceptionHandler(ErrorNegocio.class)
    public ResponseEntity<ErrorApi> negocio(ErrorNegocio e) {
        return responder(e.getStatus(), e.getMessage(), Map.of());
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ErrorApi> concurrencia(Exception e) {
        return responder(HttpStatus.CONFLICT, "El producto cambió. Recargá los datos.", Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorApi> formato(Exception e) {
        return responder(HttpStatus.BAD_REQUEST, "La solicitud tiene un formato inválido.", Map.of());
    }
}
