package com.alumni.back.portal;
import org.springframework.web.bind.annotation.*;import org.springframework.transaction.annotation.Transactional;import jakarta.servlet.http.HttpServletRequest;import java.util.*;import java.time.*;
@RestController @RequestMapping("/api/business")
public class EventController {
 private final BusinessSupport s;private final WalletService wallet;
 public EventController(BusinessSupport s,WalletService wallet){this.s=s;this.wallet=wallet;}
 private Map<String,Object> event(String id){return s.one("SELECT a.*,m.association_id,m.organizer_id,m.review_required,m.visibility,m.status,m.checkin_code FROM activity a JOIN event_meta m ON m.event_id=a.uuid WHERE a.uuid=?",id);}
 private boolean manager(Map<String,Object>a,Map<String,Object>e){return s.access.can(a,"event.manage")&&s.access.manages(a,e.get("association_id"));}
 private void readable(Map<String,Object>a,Map<String,Object>e){if(manager(a,e))return;if(!"PUBLISHED".equals(e.get("status")))s.bad("活动未开放");if("ASSOCIATION".equals(e.get("visibility"))&&s.db.queryForObject("SELECT COUNT(*) FROM association_membership WHERE association_id=? AND alumni_id=? AND status='APPROVED'",Integer.class,e.get("association_id"),s.alumni(a))==0)s.bad("仅限对应组织成员参与");}
 @GetMapping("/events") public Map<String,Object> list(@RequestParam(defaultValue="false")boolean manage,@RequestParam(defaultValue="false")boolean mine,HttpServletRequest req){
  var a=s.user(req);if(manage)s.access.require(a,"event.manage");
  String sql="SELECT e.*,m.association_id,m.review_required,m.visibility,m.status,(SELECT p.status FROM event_participation p WHERE p.event_id=e.uuid AND p.alumni_id=?) AS my_status FROM activity e JOIN event_meta m ON m.event_id=e.uuid WHERE 1=1";
  List<Object>args=new ArrayList<>();args.add(s.alumni(a));
  if(manage){if(!s.access.all(a)){sql+=" AND "+s.access.organizationCondition(a,"m.association_id");}}
  else {sql+=" AND m.status='PUBLISHED' AND (m.visibility='VERIFIED' OR EXISTS(SELECT 1 FROM association_membership am WHERE am.association_id=m.association_id AND am.alumni_id=? AND am.status='APPROVED'))";args.add(s.alumni(a));}
  if(mine){sql+=" AND EXISTS(SELECT 1 FROM event_participation p WHERE p.event_id=e.uuid AND p.alumni_id=?)";args.add(s.alumni(a));}
  return s.ok(s.db.queryForList(sql+" ORDER BY e.activity_date DESC LIMIT 500",args.toArray()));
 }
 @GetMapping("/events/{id}") public Map<String,Object> detail(@PathVariable String id,HttpServletRequest req){var a=s.user(req);var e=event(id);readable(a,e);if(!manager(a,e))e.remove("checkin_code");e.put("my_participation",s.db.queryForList("SELECT * FROM event_participation WHERE event_id=? AND alumni_id=?",id,s.alumni(a)));return s.ok(e);}
 @PostMapping("/events") @Transactional public Map<String,Object> save(@RequestBody Map<String,Object>b,HttpServletRequest req){
  var a=s.user(req);s.access.require(a,"event.manage");String id=s.text(b,"uuid",64),name=s.text(b,"name",200),detail=s.text(b,"detail",30000),venue=s.text(b,"venue",300);
  int org=s.integer(b,"association_id",0,0,Integer.MAX_VALUE),capacity=s.integer(b,"signup_total",100,1,100000);Object orgId=org==0?null:org;
  if(!s.access.manages(a,orgId))s.bad("超出组织管理范围");if(orgId!=null)s.one("SELECT tag_id FROM chapter WHERE tag_id=? AND status='approved'",orgId);
  LocalDate date,start,end;try{date=LocalDate.parse(s.text(b,"activity_date",10));start=LocalDate.parse(s.text(b,"signup_start",10));end=LocalDate.parse(s.text(b,"signup_end",10));}catch(Exception e){s.bad("请填写正确的活动及报名日期");return s.ok(null);}
  if(name.isBlank()||start.isAfter(end)||end.isAfter(date))s.bad("活动名称、报名日期或活动日期不正确");
  String visibility=s.text(b,"visibility",32);if(!List.of("VERIFIED","ASSOCIATION").contains(visibility))visibility="VERIFIED";if("ASSOCIATION".equals(visibility)&&orgId==null)s.bad("请先选择组织");
  String status=s.text(b,"status",32);if(!List.of("DRAFT","PUBLISHED","CLOSED").contains(status))status="PUBLISHED";
  if(id.isBlank()){id=s.uid();s.db.update("INSERT INTO activity(uuid,name,detail,venue,activity_date,signup_start,signup_end,signup_total) VALUES(?,?,?,?,?,?,?,?)",id,name,detail,venue,date,start,end,capacity);s.db.update("INSERT INTO event_meta(event_id,association_id,organizer_id,review_required,visibility,status,checkin_code) VALUES(?,?,?,?,?,?,?)",id,orgId,s.id(a),Boolean.TRUE.equals(b.get("review_required")),visibility,status,UUID.randomUUID().toString().substring(0,8).toUpperCase());}
  else{var old=event(id);if(!manager(a,old))s.bad("没有此活动的管理权限");s.one("SELECT uuid FROM activity WHERE uuid=? FOR UPDATE",id);int used=s.db.queryForObject("SELECT COUNT(*) FROM event_participation WHERE event_id=? AND status IN ('PENDING','APPROVED','CHECKED_IN')",Integer.class,id);if(used>capacity)s.bad("名额不能少于现有有效报名数");s.db.update("UPDATE activity SET name=?,detail=?,venue=?,activity_date=?,signup_start=?,signup_end=?,signup_total=?,updated_at=NOW() WHERE uuid=?",name,detail,venue,date,start,end,capacity,id);s.db.update("UPDATE event_meta SET association_id=?,review_required=?,visibility=?,status=? WHERE event_id=?",orgId,Boolean.TRUE.equals(b.get("review_required")),visibility,status,id);}
  s.audit(a,"SAVE_EVENT",id,name);return s.ok(Map.of("id",id));
 }
 @PostMapping("/events/{id}/signup") @Transactional public Map<String,Object> signup(@PathVariable String id,HttpServletRequest req){
  var a=s.user(req);s.one("SELECT uuid FROM activity WHERE uuid=? FOR UPDATE",id);var e=event(id);readable(a,e);
  LocalDate today=LocalDate.now(ZoneId.of("Asia/Shanghai"));LocalDate start=LocalDate.parse(e.get("signup_start").toString()),end=LocalDate.parse(e.get("signup_end").toString());if(today.isBefore(start)||today.isAfter(end))s.bad("当前不在报名时间内");
  var previous=s.db.queryForList("SELECT * FROM event_participation WHERE event_id=? AND alumni_id=?",id,s.alumni(a));if(!previous.isEmpty()&&!List.of("CANCELLED","REJECTED").contains(previous.get(0).get("status")))s.bad("请勿重复报名");
  int used=s.db.queryForObject("SELECT COUNT(*) FROM event_participation WHERE event_id=? AND status IN ('PENDING','APPROVED','CHECKED_IN')",Integer.class,id);
  if(used>=((Number)e.get("signup_total")).intValue())s.bad("活动名额已满");
  String status=Boolean.TRUE.equals(e.get("review_required"))?"PENDING":"APPROVED";
  s.db.update("INSERT INTO event_participation(id,event_id,alumni_id,status) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status),submitted_at=NOW(),checked_in_at=NULL",s.uid(),id,s.alumni(a),status);
  s.db.update("UPDATE activity SET signup_actual=? WHERE uuid=?",used+1,id);
  s.notify(s.id(a),"活动报名结果",String.valueOf(e.get("name"))+"："+status,"/service/events",null);s.behavior(a,"EVENT_SIGNUP",id);return s.ok(Map.of("status",status));
 }
 @PostMapping("/events/{id}/cancel") @Transactional public Map<String,Object> cancel(@PathVariable String id,HttpServletRequest req){var a=s.user(req);s.one("SELECT uuid FROM activity WHERE uuid=? FOR UPDATE",id);int changed=s.db.update("UPDATE event_participation SET status='CANCELLED' WHERE event_id=? AND alumni_id=? AND status IN ('PENDING','APPROVED')",id,s.alumni(a));if(changed==0)s.bad("当前报名不可取消");s.db.update("UPDATE activity SET signup_actual=GREATEST(0,signup_actual-1) WHERE uuid=?",id);return s.ok(null);}
 @GetMapping("/events/{id}/participants") public Map<String,Object> participants(@PathVariable String id,HttpServletRequest req){var a=s.user(req);var e=event(id);if(!manager(a,e))s.bad("没有此活动的管理权限");return s.ok(Map.of("checkin_code",e.get("checkin_code"),"rows",s.db.queryForList("SELECT p.*,a.chinese_name,a.ycyw_schools_attended AS department FROM event_participation p JOIN alumnus a ON a.alumni_id=p.alumni_id WHERE p.event_id=? ORDER BY p.submitted_at DESC",id)));}
 @PostMapping("/participants/{id}/review") @Transactional public Map<String,Object> review(@PathVariable String id,@RequestBody Map<String,Object>b,HttpServletRequest req){var a=s.user(req);var p=s.one("SELECT * FROM event_participation WHERE id=?",id);String eventId=String.valueOf(p.get("event_id"));s.one("SELECT uuid FROM activity WHERE uuid=? FOR UPDATE",eventId);if(!manager(a,event(eventId)))s.bad("没有此活动的管理权限");String status=s.text(b,"status",32);if(!List.of("APPROVED","REJECTED").contains(status)||!"PENDING".equals(p.get("status")))s.bad("报名状态已变化");s.db.update("UPDATE event_participation SET status=? WHERE id=? AND status='PENDING'",status,id);if("REJECTED".equals(status))s.db.update("UPDATE activity SET signup_actual=GREATEST(0,signup_actual-1) WHERE uuid=?",eventId);s.notifyAlumni(String.valueOf(p.get("alumni_id")),"活动报名审核",status,"/service/events",null);s.audit(a,"REVIEW_SIGNUP",id,status);return s.ok(null);}
 @PostMapping("/events/{id}/checkin") @Transactional public Map<String,Object> checkin(@PathVariable String id,@RequestBody Map<String,Object>b,HttpServletRequest req){
  var a=s.user(req);var e=event(id);readable(a,e);String alumni=s.text(b,"alumni_id",64);
  boolean manages=manager(a,e);if(!manages||alumni.isBlank())alumni=s.alumni(a);
  if(!manages&&!Objects.equals(e.get("checkin_code"),s.text(b,"code",64)))s.bad("签到码错误");
  if(!LocalDate.now(ZoneId.of("Asia/Shanghai")).equals(LocalDate.parse(e.get("activity_date").toString())))s.bad("请在活动当天签到");
  var p=s.one("SELECT * FROM event_participation WHERE event_id=? AND alumni_id=? FOR UPDATE",id,alumni);
  if("CHECKED_IN".equals(p.get("status")))return s.ok(Map.of("already_checked_in",true));
  if(!"APPROVED".equals(p.get("status")))s.bad("报名尚未通过或已经取消");
  s.db.update("UPDATE event_participation SET status='CHECKED_IN',checked_in_at=NOW() WHERE id=?",p.get("id"));
  wallet.award(alumni,"EVENT_CHECKIN",id,"event-checkin:"+id+":"+alumni,"活动签到："+e.get("name"));s.audit(a,"EVENT_CHECKIN",id,alumni);return s.ok(null);
 }
 @PostMapping("/events/{id}/feedback") public Map<String,Object> feedback(@PathVariable String id,@RequestBody Map<String,Object>b,HttpServletRequest req){var a=s.user(req);int rating=s.integer(b,"rating",5,1,5);int rows=s.db.update("UPDATE event_participation SET rating=?,feedback=? WHERE event_id=? AND alumni_id=? AND status='CHECKED_IN'",rating,s.text(b,"feedback",2000),id,s.alumni(a));if(rows==0)s.bad("签到后才可以评价活动");return s.ok(null);}
}
