package com.engineeranna.parkinglot.api;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ProblemDetail validation(MethodArgumentNotValidException e){
  ProblemDetail p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);p.setTitle("Validation failed");
  p.setDetail(e.getBindingResult().getFieldErrors().stream()
   .map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Invalid request"));return p;
 }
}
