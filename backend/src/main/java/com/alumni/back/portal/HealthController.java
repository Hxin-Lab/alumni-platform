package com.alumni.back.portal;
import org.springframework.web.bind.annotation.*;import org.springframework.jdbc.core.JdbcTemplate;import java.util.*;
@RestController public class HealthController{private final JdbcTemplate db;public HealthController(JdbcTemplate db){this.db=db;}@GetMapping("/api/health") public Map<String,Object> health(){db.queryForObject("SELECT 1",Integer.class);return Map.of("code",0,"data",Map.of("status","UP"));}}
