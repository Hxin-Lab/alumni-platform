package com.alumni.back.portal;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service
public class RoleAccess {
 private final JdbcTemplate db;
 public static final List<String> CODES=List.of("alumni.manage","identity.review","content.manage","association.manage","association.review","event.manage","visit.manage","feedback.manage","enterprise.manage","resource.manage","points.manage","gift.manage","analytics.view","system.manage");
 public RoleAccess(JdbcTemplate db){this.db=db;}
 public Map<String,Object> role(Map<String,Object> account){var r=db.queryForList("SELECT * FROM app_role WHERE code=?",account.get("role"));return r.isEmpty()?Map.of("scope_type","SELF","permission_codes",""):r.get(0);}
 public List<String> permissions(Map<String,Object> a){String text=Objects.toString(role(a).get("permission_codes"),"");return text.isBlank()?List.of():Arrays.asList(text.split(","));}
 public boolean can(Map<String,Object> a,String code){var p=permissions(a);return p.contains("*")||p.contains(code);}
 public void require(Map<String,Object> a,String code){if(!can(a,code))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"当前角色没有此操作权限");}
 public boolean staff(Map<String,Object> a){return !permissions(a).isEmpty();}
 public boolean all(Map<String,Object> a){return "ALL".equals(role(a).get("scope_type"));}
 public int association(Map<String,Object> a){var r=db.queryForList("SELECT association_id FROM account_scope WHERE account_id=?",a.get("id"));return r.isEmpty()?-1:((Number)r.get(0).get("association_id")).intValue();}
 public boolean departmentScope(Map<String,Object>a){return "DEPARTMENT".equals(role(a).get("scope_type"));}
 public String department(Map<String,Object>a){var r=db.queryForList("SELECT department FROM account_department_scope WHERE account_id=?",a.get("id"));return r.isEmpty()?"":String.valueOf(r.get(0).get("department"));}
 private String literal(Object v){return "'"+String.valueOf(v).replace("'","''")+"'";}
 public String alumniCondition(Map<String,Object>a,String column){if(all(a))return "1=1";if(departmentScope(a))return column+" IN (SELECT p.alumni_id FROM alumnus p JOIN account_department_scope ds ON ds.department=p.ycyw_schools_attended WHERE ds.account_id="+literal(a.get("id"))+")";if("ASSOCIATION".equals(role(a).get("scope_type")))return column+" IN (SELECT m.alumni_id FROM association_membership m JOIN account_scope sc ON sc.association_id=m.association_id WHERE sc.account_id="+literal(a.get("id"))+" AND m.status='APPROVED')";return "1=0";}
 public String organizationCondition(Map<String,Object>a,String column){if(all(a))return "1=1";if(departmentScope(a))return column+" IN (SELECT x.association_id FROM association_extra x JOIN account_department_scope ds ON ds.department=x.department WHERE ds.account_id="+literal(a.get("id"))+")";if("ASSOCIATION".equals(role(a).get("scope_type")))return column+" IN (SELECT sc.association_id FROM account_scope sc WHERE sc.account_id="+literal(a.get("id"))+")";return "1=0";}
 public void requireAlumni(Map<String,Object>a,Object id){if(db.queryForObject("SELECT COUNT(*) FROM alumnus p WHERE p.alumni_id=? AND "+alumniCondition(a,"p.alumni_id"),Integer.class,id)==0)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"超出校友数据管理范围");}
 public boolean manages(Map<String,Object>a,Object associationId){return all(a)||(associationId!=null&&db.queryForObject("SELECT COUNT(*) FROM chapter c WHERE c.tag_id=? AND "+organizationCondition(a,"c.tag_id"),Integer.class,associationId)>0);}
}
