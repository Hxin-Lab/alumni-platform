package com.alumni.back.portal;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
@Service
public class PortalSecurity {
 private final JdbcTemplate db;private final RoleAccess roles;
 private final java.util.concurrent.ConcurrentHashMap<String,long[]> attempts=new java.util.concurrent.ConcurrentHashMap<>();
 public PortalSecurity(JdbcTemplate db,RoleAccess roles){this.db=db;this.roles=roles;}
 private String digest(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 public synchronized void throttle(String ip){
  long now=System.currentTimeMillis();attempts.entrySet().removeIf(e->now-e.getValue()[0]>300000);
  long[] value=attempts.computeIfAbsent(ip,k->new long[]{now,0});if(++value[1]>30)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"尝试次数过多，请稍后再试");
 }
 public void clearAttempts(String ip){attempts.remove(ip);}
 public Map<String,Object> authenticate(String token){
  if(token==null||!token.matches("[a-f0-9]{64}"))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"请先登录");
  var rows=db.queryForList("SELECT a.id,a.username,a.display_name,a.role,a.status,a.alumni_id FROM app_session s JOIN portal_account a ON a.id=s.account_id WHERE s.token_hash=? AND s.expires_at>NOW()",digest(token));
  if(rows.isEmpty())throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"登录已失效，请重新登录");
  var account=rows.get(0);if("FROZEN".equals(account.get("status")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"账号已冻结，请联系管理员");
  return account;
 }
 public Map<String,Object> session(Map<String,Object> a,String existing){
  String token=existing;
  if(token==null){byte[] bytes=new byte[32];new SecureRandom().nextBytes(bytes);token=HexFormat.of().formatHex(bytes);db.update("INSERT INTO app_session(token_hash,account_id,expires_at) VALUES(?,?,DATE_ADD(NOW(),INTERVAL 12 HOUR))",digest(token),a.get("id"));}
  Map<String,Object> user=new LinkedHashMap<>();for(String key:List.of("id","username","display_name","role","status","alumni_id"))user.put(key,a.get(key));
  user.put("permissions",roles.permissions(a));user.put("scope_type",roles.role(a).get("scope_type"));return Map.of("token",token,"user",user);
 }
 public void logout(String token,Map<String,Object>a){db.update("DELETE FROM app_session WHERE token_hash=? AND account_id=?",digest(token),a.get("id"));}
}
