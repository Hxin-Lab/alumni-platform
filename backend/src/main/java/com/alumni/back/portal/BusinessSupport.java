package com.alumni.back.portal;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
@Service
public class BusinessSupport {
 public final JdbcTemplate db;public final RoleAccess access;
 public BusinessSupport(JdbcTemplate db,RoleAccess access){this.db=db;this.access=access;}
 @SuppressWarnings("unchecked") public Map<String,Object> user(HttpServletRequest r){return (Map<String,Object>)r.getAttribute("portalAccount");}
 public String id(Map<String,Object> a){return String.valueOf(a.get("id"));}
 public String alumni(Map<String,Object> a){if(a.get("alumni_id")==null)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"请先认证");return String.valueOf(a.get("alumni_id"));}
 public String uid(){return System.currentTimeMillis()+"-"+UUID.randomUUID().toString().substring(0,18);}
 public String text(Map<String,Object> b,String k,int max){String v=Objects.toString(b.get(k),"").trim();if(v.length()>max)bad("内容超过长度限制："+k);return v;}
 public int integer(Map<String,Object> b,String k,int fallback,int min,int max){String s=Objects.toString(b.get(k),"");if(s.isBlank())return fallback;try{int n=Integer.parseInt(s);if(n<min||n>max)bad("数值超出允许范围");return n;}catch(NumberFormatException e){bad("请输入有效数字");return 0;}}
 public void bad(String m){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,m);}
 public Map<String,Object> ok(Object d){Map<String,Object> r=new LinkedHashMap<>();r.put("code",0);r.put("data",d);return r;}
 public Map<String,Object> one(String sql,Object...args){var r=db.queryForList(sql,args);if(r.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在");return r.get(0);}
 public void audit(Map<String,Object> a,String action,String business,String detail){db.update("INSERT INTO audit_log(id,operator_id,action,business_id,detail) VALUES(?,?,?,?,?)",uid(),id(a),action,business,detail);}
 public void notify(String account,String title,String body,String link,String dedupe){db.update("INSERT IGNORE INTO notification(id,account_id,title,body,link,dedupe_key) VALUES(?,?,?,?,?,?)",uid(),account,title,body,link,dedupe);}
 public void notifyAlumni(String alumni,String title,String body,String link,String key){var rows=db.queryForList("SELECT id FROM portal_account WHERE alumni_id=?",alumni);for(var row:rows)notify(String.valueOf(row.get("id")),title,body,link,key);}
 public void behavior(Map<String,Object>a,String action,String business){db.update("INSERT INTO behavior_event(id,account_id,action,business_id) VALUES(?,?,?,?)",uid(),id(a),action,business);}
}
