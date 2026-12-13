package ort.da.obligatorioDA.exceptions;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final int errorCodeStatus= 299; //cambiar si se quiere otro codigo para indicar excepcionde aplicacion

  @ExceptionHandler(BattleException.class)
  public ResponseEntity<String> manejarException(BattleException ex) {  
        return ResponseEntity.status(errorCodeStatus).body(ex.getMessage());
  }
}

