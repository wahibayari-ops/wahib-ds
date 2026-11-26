package tn.sesame.driveeasy.location.controller;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class LocationExceptionHandler {
  @ExceptionHandler(NotFoundException.class) ResponseEntity<Map<String,Object>> nf(NotFoundException e){return error(HttpStatus.NOT_FOUND,e.getMessage());}
  @ExceptionHandler(ConflictException.class) ResponseEntity<Map<String,Object>> cf(ConflictException e){return error(HttpStatus.CONFLICT,e.getMessage());}
  @ExceptionHandler(BadRequestException.class) ResponseEntity<Map<String,Object>> br(BadRequestException e){return error(HttpStatus.BAD_REQUEST,e.getMessage());}
  @ExceptionHandler(InternalException.class) ResponseEntity<Map<String,Object>> ie(InternalException e){return error(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());}
  @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> iv(MethodArgumentNotValidException e){return error(HttpStatus.BAD_REQUEST,"Données invalides");}
  private ResponseEntity<Map<String,Object>> error(HttpStatus s,String m){return ResponseEntity.status(s).body(Map.of("timestamp",Instant.now().toString(),"status",s.value(),"message",m));}
}
