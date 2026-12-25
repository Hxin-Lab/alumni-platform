package com.alumni.back.portal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;
import java.util.concurrent.TimeUnit;
@RestController
@RequestMapping("/api/portal")
public class PortalController {
 private final JdbcTemplate db;private final PortalSecurity security;private final WalletService wallet;private final BusinessSupport support;
 public PortalController(JdbcTemplate db,PortalSecurity security,WalletService wallet,BusinessSupport support){this.db=db;this.security=security;this.wallet=wallet;this.support=support;}
 private String text(Map<String,Object> body,String key,int max){String s=Objects.toString(body.get(key),"").trim();if(s.length()>max)fail("输入内容过长");return s;}
 private void fail(String message){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
 private Map<String,Object> ok(Object data){Map<String,Object> result=new HashMap<>();result.put("code",0);result.put("data",data);return result;}
 @SuppressWarnings("unchecked") private Map<String,Object> user(HttpServletRequest req){return (Map<String,Object>)req.getAttribute("portalAccount");}
 private Map<String,Object> admin(HttpServletRequest req,String permission){var u=user(req);support.access.require(u,permission);return u;}
 private void audit(String actor,String action,String id,String detail){db.update("INSERT INTO audit_log(id,operator_id,action,business_id,detail) VALUES(?,?,?,?,?)",UUID.randomUUID().toString(),actor,action,id,detail);}
 @GetMapping("/home") public Map<String,Object> home(){return ok(Map.of("school","重庆文理学院","activities",db.queryForList("SELECT e.uuid,e.name,e.activity_date,e.venue FROM activity e JOIN event_meta m ON m.event_id=e.uuid WHERE m.status='PUBLISHED' AND m.visibility='VERIFIED' ORDER BY e.activity_date DESC LIMIT 4"),"news",db.queryForList("SELECT id,title,category,DATE_FORMAT(created_at,\'%Y-%m-%d\') AS created_at FROM community_content WHERE content_type=\'NEWS\' AND status=\'PUBLISHED\' ORDER BY created_at DESC LIMIT 3"),"chapters",db.queryForList("SELECT c.tag_id,t.name,(SELECT COUNT(*) FROM association_membership m WHERE m.association_id=c.tag_id AND m.status=\'APPROVED\') AS total FROM chapter c JOIN tag t ON t.id=c.tag_id WHERE c.status='approved' LIMIT 4")));}
 @PostMapping("/register") @Transactional public Map<String,Object> register(@RequestBody Map<String,Object> body){
  String name=text(body,"displayName",40),username=text(body,"username",32),password=Objects.toString(body.get("password"),"");
  if(!username.matches("[A-Za-z0-9_]{3,32}")||name.isBlank()||password.length()<8||password.length()>72)fail("请填写姓名、3至32位字母数字账号及8至72位密码");
  String id=UUID.randomUUID().toString();
  db.update("INSERT INTO portal_account(id,username,password_hash,display_name) VALUES(?,?,?,?)",id,username,Passwords.hash(password),name);
  return ok(Map.of("registered",true));
 }
 @PostMapping("/login") public Map<String,Object> login(@RequestBody Map<String,Object> body,HttpServletRequest req){
  String username=text(body,"username",32),password=Objects.toString(body.get("password"),"");
  if(password.length()>72)fail("账号或密码错误");
  security.throttle(req.getRemoteAddr());
  var rows=db.queryForList("SELECT * FROM portal_account WHERE username=? OR alumni_id=? ORDER BY (username=?) DESC LIMIT 1",username,username,username);
  if(rows.isEmpty()||!Passwords.matches(password,Objects.toString(rows.get(0).get("password_hash"),"")))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"账号或密码错误");
  var account=rows.get(0);if("FROZEN".equals(account.get("status")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"账号已冻结");
  security.clearAttempts(req.getRemoteAddr());return ok(security.session(account,null));
 }
 @GetMapping("/me") public Map<String,Object> me(HttpServletRequest req){return ok(security.session(user(req),(String)req.getAttribute("Authorization")));}
 @PostMapping("/logout") public Map<String,Object> logout(HttpServletRequest req){security.logout((String)req.getAttribute("Authorization"),user(req));return ok(null);}
 @GetMapping("/verification") public Map<String,Object> applications(HttpServletRequest req){return ok(db.queryForList("SELECT id,student_no,applicant_name,supplementary_note,status,reject_reason,submitted_at,reviewed_at FROM identity_application WHERE account_id=? ORDER BY submitted_at DESC,id DESC",user(req).get("id")));}
 @PostMapping("/verification") @Transactional public Map<String,Object> apply(@RequestBody Map<String,Object> body,HttpServletRequest req){
  String accountId=String.valueOf(user(req).get("id"));
  var account=db.queryForMap("SELECT * FROM portal_account WHERE id=? FOR UPDATE",accountId);
  if(!List.of("UNVERIFIED","REJECTED").contains(account.get("status")))fail("当前状态不能提交申请，请勿重复提交");
  String number=text(body,"studentNo",64),name=text(body,"applicantName",100),note=text(body,"note",1000);
  if(!number.matches("[A-Za-z0-9_-]{4,64}")||name.isBlank())fail("请填写有效学号和姓名");
  String id=System.currentTimeMillis()+"-"+UUID.randomUUID().toString();
  db.update("INSERT INTO identity_application(id,account_id,student_no,applicant_name,supplementary_note) VALUES(?,?,?,?,?)",id,accountId,number,name,note);
  db.update("UPDATE portal_account SET status='PENDING',updated_at=NOW() WHERE id=?",accountId);
  audit(accountId,"SUBMIT_VERIFICATION",id,"提交学号认证");return ok(Map.of("id",id));
 }
 @GetMapping("/admin/stats") public Map<String,Object> stats(HttpServletRequest req){var a=user(req);if(!support.access.staff(a))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"无管理权限");String scope=support.access.alumniCondition(a,"alumni_id");return ok(Map.of("alumni",db.queryForObject("SELECT COUNT(*) FROM alumnus WHERE role='alumni' AND "+scope,Integer.class),"pending",db.queryForObject("SELECT COUNT(*) FROM identity_application WHERE status='PENDING' AND "+support.access.alumniCondition(a,"student_no"),Integer.class),"verified",db.queryForObject("SELECT COUNT(*) FROM portal_account WHERE status='VERIFIED' AND "+scope,Integer.class),"activities",db.queryForObject("SELECT COUNT(*) FROM event_meta WHERE "+support.access.organizationCondition(a,"association_id"),Integer.class)));}
 @GetMapping("/admin/applications") public Map<String,Object> reviewList(HttpServletRequest req){var manager=admin(req,"identity.review");return ok(db.queryForList("SELECT v.*,a.username,a.status AS account_status,p.chinese_name AS archive_name,p.ycyw_schools_attended AS department,p.year_left FROM identity_application v JOIN portal_account a ON a.id=v.account_id LEFT JOIN alumnus p ON p.alumni_id=v.student_no WHERE "+support.access.alumniCondition(manager,"v.student_no")+" ORDER BY v.submitted_at DESC,v.id DESC LIMIT 500"));}
 @PostMapping("/admin/applications/{id}/review") @Transactional public Map<String,Object> review(@PathVariable String id,@RequestBody Map<String,Object> body,HttpServletRequest req){
  var manager=admin(req,"identity.review");String actor=String.valueOf(manager.get("id"));
  var rows=db.queryForList("SELECT * FROM identity_application WHERE id=? FOR UPDATE",id);
  if(rows.isEmpty())fail("申请不存在");var application=rows.get(0);support.access.requireAlumni(manager,application.get("student_no"));
  if(!"PENDING".equals(application.get("status")))fail("这条申请已经处理，请刷新列表");
  String accountId=String.valueOf(application.get("account_id"));
  var applicant=db.queryForMap("SELECT * FROM portal_account WHERE id=? FOR UPDATE",accountId);
  if(!"PENDING".equals(applicant.get("status")))fail("申请人状态已变化，请先核对账号");
  String decision=text(body,"decision",16),reason=text(body,"reason",1000);
  if("REJECTED".equals(decision)){
   if(reason.isBlank())fail("请填写驳回原因");
   db.update("UPDATE identity_application SET status='REJECTED',reject_reason=?,reviewer_id=?,reviewed_at=NOW() WHERE id=?",reason,actor,id);
   db.update("UPDATE portal_account SET status='REJECTED',updated_at=NOW() WHERE id=?",accountId);
  }else if("APPROVED".equals(decision)){
   String studentNo=String.valueOf(application.get("student_no"));
   var archives=db.queryForList("SELECT * FROM alumnus WHERE alumni_id=? AND role='alumni' FOR UPDATE",studentNo);
   if(archives.isEmpty())fail("学校名册中没有此学号，请先核实并建立校友档案");
   if(!Objects.equals(archives.get(0).get("chinese_name"),application.get("applicant_name")))fail("申请姓名与学校档案不一致，请核对后处理");
   if(db.queryForObject("SELECT COUNT(*) FROM portal_account WHERE alumni_id=? AND id<>?",Integer.class,studentNo,accountId)>0)fail("该档案已被其他账号认领");
   db.update("UPDATE portal_account SET status='VERIFIED',alumni_id=?,display_name=?,updated_at=NOW() WHERE id=?",studentNo,application.get("applicant_name"),accountId);
   db.update("UPDATE identity_application SET status='APPROVED',reviewer_id=?,reviewed_at=NOW() WHERE id=?",actor,id);
   db.update("UPDATE alumnus SET state=1,update_time=NOW() WHERE alumni_id=?",studentNo);
   db.update("INSERT INTO alumni_card(id,alumni_id,card_no) VALUES(?,?,?)",UUID.randomUUID().toString(),studentNo,"CQWL"+studentNo);
  }else fail("无效的审核结果");
  if("APPROVED".equals(decision))wallet.award(String.valueOf(application.get("student_no")),"VERIFY",id,"verify:"+application.get("student_no"),"校友身份认证通过");
  support.notify(accountId,"身份认证审核结果","APPROVED".equals(decision)?"认证通过，欢迎加入校友平台":reason,"/alumni/verification","identity:"+id);
  audit(actor,decision,id,reason);return ok(null);
 }
 @GetMapping("/admin/alumni") public Map<String,Object> alumni(HttpServletRequest req){var manager=admin(req,"alumni.manage");return ok(db.queryForList("SELECT a.alumni_id,a.chinese_name,a.email,a.contact_number,a.id_card,(SELECT t.major FROM tertiary_information t WHERE t.alumni_id=a.alumni_id ORDER BY t.id LIMIT 1) AS major,a.study_period_start,a.study_period_end,a.ycyw_schools_attended AS department,a.current_location,a.year_left,a.state,a.archived,p.username,p.id AS account_id,p.status AS account_status FROM alumnus a LEFT JOIN portal_account p ON p.alumni_id=a.alumni_id WHERE a.role='alumni' AND "+support.access.alumniCondition(manager,"a.alumni_id")+" ORDER BY a.alumni_id LIMIT 500"));}
 @PostMapping("/admin/alumni") @Transactional public Map<String,Object> addAlumni(@RequestBody Map<String,Object> body,HttpServletRequest req){
  var manager=admin(req,"alumni.manage");String actor=String.valueOf(manager.get("id")),number=text(body,"studentNo",64),name=text(body,"name",100),department=text(body,"department",200);
  if(!number.matches("[A-Za-z0-9_-]{4,64}")||name.isBlank())fail("请填写学号和姓名");if(!support.access.all(manager)&&(!support.access.departmentScope(manager)||!department.equals(support.access.department(manager))))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"只能在本学院建立档案");
  db.update("INSERT INTO alumnus(alumni_id,chinese_name,ycyw_schools_attended,current_location,role,state) VALUES(?,?,?,?,'alumni',0)",number,name,department,text(body,"city",100));
  audit(actor,"CREATE_ARCHIVE",number,"新增校友档案");return ok(null);
 }
 @GetMapping("/admin/accounts") public Map<String,Object> accounts(HttpServletRequest req){admin(req,"system.manage");return ok(db.queryForList("SELECT id,username,display_name,role,status,alumni_id,created_at FROM portal_account ORDER BY created_at DESC LIMIT 500"));}
 @PostMapping("/admin/accounts/{id}/status") @Transactional public Map<String,Object> freeze(@PathVariable String id,@RequestBody Map<String,Object> body,HttpServletRequest req){
  String actor=String.valueOf(admin(req,"system.manage").get("id"));if(actor.equals(id))fail("不能冻结当前管理员");
  var account=db.queryForMap("SELECT * FROM portal_account WHERE id=? FOR UPDATE",id);
  if("admin".equals(account.get("role")))fail("本入口仅处理校友账号");
  String status;
  if(Boolean.TRUE.equals(body.get("frozen")))status="FROZEN";
  else if(account.get("alumni_id")!=null)status="VERIFIED";
  else {var apps=db.queryForList("SELECT status FROM identity_application WHERE account_id=? ORDER BY submitted_at DESC,id DESC LIMIT 1",id);status=apps.isEmpty()?"UNVERIFIED":String.valueOf(apps.get(0).get("status"));if("APPROVED".equals(status))status="UNVERIFIED";}
  db.update("UPDATE portal_account SET status=?,updated_at=NOW() WHERE id=?",status,id);
  audit(actor,"ACCOUNT_STATUS",id,status);return ok(null);
 }
 @GetMapping("/profile") public Map<String,Object> profile(HttpServletRequest req){var u=user(req);Object id=u.get("alumni_id");return ok(Map.of("base",db.queryForMap("SELECT alumni_id,chinese_name,email,contact_number,current_location,ycyw_schools_attended,year_left,birthday FROM alumnus WHERE alumni_id=?",id),"education",db.queryForList("SELECT university_college,degree,major,graduation_year FROM tertiary_information WHERE alumni_id=?",id),"employment",db.queryForList("SELECT company_organization,job_title,industry,country_region FROM carrer_information WHERE alumni_id=?",id)));}
 @PutMapping("/profile") public Map<String,Object> updateProfile(@RequestBody Map<String,Object> body,HttpServletRequest req){var u=user(req);String birthday=text(body,"birthday",10);if(!birthday.isBlank())try{if(java.time.LocalDate.parse(birthday).isAfter(java.time.LocalDate.now()))fail("生日不能晚于今天");}catch(java.time.format.DateTimeParseException e){fail("生日格式应为年-月-日");}db.update("UPDATE alumnus SET email=?,contact_number=?,current_location=?,birthday=?,update_time=NOW() WHERE alumni_id=?",text(body,"email",200),text(body,"contactNumber",64),text(body,"city",100),birthday.isBlank()?null:birthday,u.get("alumni_id"));return ok(null);}
 @GetMapping("/card") public Map<String,Object> card(HttpServletRequest req){Object id=user(req).get("alumni_id");var rows=db.queryForList("SELECT c.card_no,c.status,c.issued_at,a.chinese_name,a.alumni_id,a.ycyw_schools_attended FROM alumni_card c JOIN alumnus a ON a.alumni_id=c.alumni_id WHERE c.alumni_id=? AND c.status='ACTIVE'",id);if(rows.isEmpty())fail("暂无有效校友卡");var card=rows.get(0);card.put("credential",CardCredential.issue(id));card.put("title",db.queryForObject("SELECT setting_value FROM system_setting WHERE setting_key=\'card.title\'",String.class));card.put("background",db.queryForObject("SELECT setting_value FROM system_setting WHERE setting_key=\'card.background\'",String.class));card.put("avatar_file_id",Objects.toString(db.queryForList("SELECT avatar_file_id FROM profile_preferences WHERE alumni_id=?",id).stream().findFirst().map(p->p.get("avatar_file_id")).orElse(""),""));return ok(card);}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("code",e.getStatusCode().value(),"msg",Objects.toString(e.getReason(),"请求失败")));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> conflict(){return ResponseEntity.status(409).body(Map.of("code",409,"msg","账号、学号或档案已被使用，请核对后重试"));}
}
