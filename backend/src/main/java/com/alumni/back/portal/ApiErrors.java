package com.alumni.back.portal;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.dao.DataIntegrityViolationException;import java.util.*;
@RestControllerAdvice public class ApiErrors {
@ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> bad(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("code",e.getStatusCode().value(),"msg",Objects.toString(e.getReason(),"请求失败")));}
@ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> duplicate(){return ResponseEntity.status(409).body(Map.of("code",409,"msg","记录重复或数据不符合要求，请核对后重试"));}
}
