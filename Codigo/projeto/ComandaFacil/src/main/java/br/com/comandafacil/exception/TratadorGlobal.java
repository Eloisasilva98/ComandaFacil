package br.com.comandafacil.exception;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;
@RestControllerAdvice public class TratadorGlobal {
 @ExceptionHandler(RegraNegocioException.class) public ResponseEntity<?> negocio(RegraNegocioException e){return ResponseEntity.badRequest().body(Map.of("erro",e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<?> validacao(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(Map.of("erro","Dados inválidos: "+e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+" "+x.getDefaultMessage()).findFirst().orElse("verifique os campos")));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> integridade(DataIntegrityViolationException e){return ResponseEntity.status(409).body(Map.of("erro","Operação não permitida por restrição do banco de dados."));}
}
