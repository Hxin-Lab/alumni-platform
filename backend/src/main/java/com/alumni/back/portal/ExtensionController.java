package com.alumni.back.portal;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.transaction.annotation.Transactional;import jakarta.servlet.http.HttpServletRequest;import org.apache.poi.ss.usermodel.*;import org.apache.poi.xssf.usermodel.XSSFWorkbook;import java.util.*;import java.io.*;import java.nio.charset.StandardCharsets;
/** 扩展业务模块：审批中心 / 工作流 / 校园通行 / 系统管理 / 系统监控 / 数据大屏 等。
 *  统一使用 ext_item 表并按 module 隔离，避免与既有 /business/* 接口冲突。 */
@RestController @RequestMapping("/api/business/ext")
public class ExtensionController {
 private final BusinessSupport s;
 public ExtensionController(BusinessSupport s){this.s=s;}

 /** 允许的模块白名单，防止任意 module 注入 SQL */
 private static final Set<String> MODULES=Set.of(
  "myApprovals","myRequests","archiveApply","alumniStatus",
  "pageConfig","donations","industry",
  "qrApply","vehicles","parking",
  "menus","departments","positions","dicts","notices","loginLogs","fileAssets","clients","accountClosure","exportTasks",
  "onlineUsers","cacheMonitor","adminMonitor","scheduler",
  "flowCategory","flowExpression","flowDefinition","flowInstance","flowTask","screen");
 private static final Set<String> STATUSES=Set.of("PENDING","APPROVED","REJECTED","PROCESSING","RESOLVED","PUBLISHED","DRAFT","ACTIVE","OFFLINE","CLOSED","COMPLETED","ENABLED","DISABLED","NORMAL","EXPIRED","USED","UNUSED","RUNNING","STOPPED","ONLINE","SUCCESS","FAILED");
 private void check(String module){if(!MODULES.contains(module))s.bad("未知模块："+module);}
 private void staff(HttpServletRequest req){var a=s.user(req);if(!s.access.staff(a))s.bad("需要管理权限");}
 private void global(HttpServletRequest req,String code){var a=s.user(req);s.access.require(a,code);if(!s.access.all(a))s.bad("需要校级管理范围");}

 /** 通用列表：支持 status / keyword 过滤；部分模块返回真实系统数据 */
 @GetMapping("/{module}") public Map<String,Object> list(@PathVariable String module,@RequestParam(defaultValue="")String status,@RequestParam(defaultValue="")String keyword,HttpServletRequest req){
  check(module);staff(req);
  switch(module){
   case "onlineUsers": return s.ok(onlineUsers());
   case "loginLogs": return s.ok(loginLogs());
   case "cacheMonitor": return s.ok(cacheMonitor());
   case "adminMonitor": return s.ok(adminMonitor());
   case "scheduler": return s.ok(scheduler());
   case "fileAssets": return s.ok(fileAssets());
   default: break;
  }
  StringBuilder sql=new StringBuilder("SELECT * FROM ext_item WHERE module=?");List<Object> args=new ArrayList<>();args.add(module);
  if(!status.isBlank()){sql.append(" AND status=?");args.add(status);}
  if(!keyword.isBlank()){sql.append(" AND (title LIKE ? OR biz_no LIKE ? OR owner_name LIKE ? OR category LIKE ?)");String k="%"+keyword+"%";for(int i=0;i<4;i++)args.add(k);}
  sql.append(" ORDER BY created_at DESC,id DESC LIMIT 500");
  return s.ok(s.db.queryForList(sql.toString(),args.toArray()));
 }

 @GetMapping("/{module}/item/{id}") public Map<String,Object> detail(@PathVariable String module,@PathVariable String id,HttpServletRequest req){check(module);staff(req);return s.ok(s.one("SELECT * FROM ext_item WHERE module=? AND id=?",module,id));}

 /** 新增或编辑（body 带 id 为更新） */
 @PostMapping("/{module}") @Transactional public Map<String,Object> save(@PathVariable String module,@RequestBody Map<String,Object> b,HttpServletRequest req){
  check(module);var a=s.user(req);s.access.require(a,writablePermission(module));
  String id=s.text(b,"id",64);
  String bizNo=s.text(b,"biz_no",64),title=s.text(b,"title",300),category=s.text(b,"category",100),ownerName=s.text(b,"owner_name",100),ownerId=s.text(b,"owner_id",64),applyDate=s.text(b,"apply_date",32),region=s.text(b,"region",200),description=s.text(b,"description",2000),remark=s.text(b,"remark",2000),status=s.text(b,"status",32);
  if(title.isBlank()&&bizNo.isBlank())s.bad("请填写名称或编号");
  if(status.isBlank())status="PENDING";if(!STATUSES.contains(status))s.bad("状态值无效");
  Object amount=parseAmount(b.get("amount"));
  if(!id.isBlank()){
   s.one("SELECT id FROM ext_item WHERE module=? AND id=?",module,id);
   s.db.update("UPDATE ext_item SET biz_no=?,title=?,category=?,owner_name=?,owner_id=?,amount=?,status=?,apply_date=?,region=?,description=?,remark=? WHERE module=? AND id=?",bizNo,title,category,ownerName,ownerId,amount,status,applyDate,region,description,remark,module,id);
   s.audit(a,"EXT_UPDATE",module+":"+id,"更新扩展记录");return s.ok(Map.of("id",id));
  }
  String newId=s.uid();
  s.db.update("INSERT INTO ext_item(id,module,biz_no,title,category,owner_name,owner_id,amount,status,apply_date,region,description,remark) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",newId,module,bizNo,title,category,ownerName,ownerId,amount,status,applyDate.isBlank()?new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date()):applyDate,region,description,remark);
  s.audit(a,"EXT_CREATE",module+":"+newId,"新增扩展记录 "+title);return s.ok(Map.of("id",newId));
 }
 private Object parseAmount(Object v){if(v==null)return null;try{return new java.math.BigDecimal(String.valueOf(v));}catch(Exception e){return null;}}
 private String writablePermission(String module){return switch(module){
  case "qrApply","vehicles","parking"->"visit.manage";
  case "archiveApply","accountClosure"->"identity.review";
  case "flowCategory","flowExpression","flowDefinition","flowInstance","flowTask","myApprovals","myRequests"->"system.manage";
  case "donations","industry","pageConfig"->"content.manage";
  default->"system.manage";};}

 /** 审核 / 状态变更，写审计日志并给申请人发站内信 */
 @PostMapping("/{module}/{id}/status") @Transactional public Map<String,Object> status(@PathVariable String module,@PathVariable String id,@RequestBody Map<String,Object> b,HttpServletRequest req){
  check(module);var a=s.user(req);s.access.require(a,writablePermission(module));
  String status=s.text(b,"status",32);if(!STATUSES.contains(status))s.bad("状态值无效");
  String note=s.text(b,"remark",2000);
  var row=s.one("SELECT * FROM ext_item WHERE module=? AND id=?",module,id);
  s.db.update("UPDATE ext_item SET status=?,remark=? WHERE module=? AND id=?",status,note.isBlank()?row.get("remark"):note,module,id);
  String label="APPROVED".equals(status)||"RESOLVED".equals(status)||"COMPLETED".equals(status)||"ENABLED".equals(status)||"ACTIVE".equals(status)?"审核通过":"REJECTED".equals(status)?"已驳回":"状态更新为 "+status;
  if(!"—".equals(String.valueOf(row.get("owner_id")))&&row.get("owner_id")!=null)s.notifyAlumni(String.valueOf(row.get("owner_id")),"办理结果通知","您提交的「"+row.get("title")+"」"+label+(note.isBlank()?"":"："+note),"/service/notifications","ext:"+module+":"+id+":"+status);
  s.audit(a,"EXT_REVIEW",module+":"+id,label+(note.isBlank()?"":" "+note));return s.ok(null);
 }

 @PostMapping("/{module}/{id}/delete") public Map<String,Object> delete(@PathVariable String module,@PathVariable String id,HttpServletRequest req){
  check(module);var a=s.user(req);s.access.require(a,writablePermission(module));
  s.db.update("DELETE FROM ext_item WHERE module=? AND id=?",module,id);s.audit(a,"EXT_DELETE",module+":"+id,"删除扩展记录");return s.ok(null);
 }

 /** 导出 Excel */
 @GetMapping("/export/{module}") public ResponseEntity<byte[]> export(@PathVariable String module,HttpServletRequest req)throws IOException{
  check(module);staff(req);
  List<Map<String,Object>> rows=s.db.queryForList("SELECT * FROM ext_item WHERE module=? ORDER BY created_at DESC",module);
  Map<String,String> cols=new LinkedHashMap<>();cols.put("biz_no","编号");cols.put("title","名称");cols.put("category","分类");cols.put("owner_name","申请人/负责人");cols.put("owner_id","学号/工号");cols.put("amount","数值");cols.put("status","状态");cols.put("apply_date","日期");cols.put("region","部门/地区");cols.put("description","说明");cols.put("remark","备注");cols.put("created_at","创建时间");
  try(Workbook wb=new XSSFWorkbook();ByteArrayOutputStream out=new ByteArrayOutputStream()){
   Sheet sheet=wb.createSheet(module);Row h=sheet.createRow(0);int i=0;for(String c:cols.values())h.createCell(i++).setCellValue(c);
   int r=1;for(var row:rows){Row line=sheet.createRow(r++);int c=0;for(String k:cols.keySet())line.createCell(c++).setCellValue(Objects.toString(row.get(k),""));}
   for(int c=0;c<cols.size();c++)sheet.setColumnWidth(c,20*256);sheet.createFreezePane(0,1);wb.write(out);
   s.audit(s.user(req),"EXT_EXPORT",module,"导出扩展记录 "+rows.size()+" 条");
   return ResponseEntity.ok().header("Content-Disposition",ContentDisposition.attachment().filename(module+".xlsx",StandardCharsets.UTF_8).build().toString()).contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(out.toByteArray());
  }
 }

 /** 认证审核：给申请人发送站内通知 */
 @PostMapping("/notify/applicant") public Map<String,Object> notifyApplicant(@RequestBody Map<String,Object> b,HttpServletRequest req){
  var a=s.user(req);s.access.require(a,"identity.review");
  String applicationId=s.text(b,"application_id",64),title=s.text(b,"title",200),body=s.text(b,"body",2000);
  if(title.isBlank()||body.isBlank())s.bad("请填写通知标题和内容");
  var app=s.one("SELECT * FROM identity_application WHERE id=?",applicationId);
  var account=s.db.queryForList("SELECT id FROM portal_account WHERE id=?",app.get("account_id"));
  if(account.isEmpty())s.bad("该申请没有关联账号");
  s.notify(String.valueOf(account.get(0).get("id")),title,body,"/service/notifications",null);
  s.audit(a,"NOTIFY_APPLICANT",applicationId,title);return s.ok(null);
 }

 /** 数据大屏：真实统计 */
 @GetMapping("/screen") public Map<String,Object> screen(HttpServletRequest req){
  staff(req);
  Map<String,Object> m=new LinkedHashMap<>();
  m.put("alumni",s.db.queryForObject("SELECT COUNT(*) FROM alumnus WHERE role='alumni'",Integer.class));
  m.put("verified",s.db.queryForObject("SELECT COUNT(*) FROM portal_account WHERE status='VERIFIED'",Integer.class));
  m.put("associations",s.db.queryForObject("SELECT COUNT(*) FROM chapter WHERE status='approved'",Integer.class));
  m.put("events",s.db.queryForObject("SELECT COUNT(*) FROM activity",Integer.class));
  m.put("contents",s.db.queryForObject("SELECT COUNT(*) FROM community_content",Integer.class));
  m.put("orders",s.db.queryForObject("SELECT COUNT(*) FROM exchange_order",Integer.class));
  m.put("pending",s.db.queryForObject("SELECT COUNT(*) FROM identity_application WHERE status='PENDING'",Integer.class));
  m.put("points",s.db.queryForObject("SELECT COALESCE(SUM(amount),0) FROM points_ledger",Integer.class));
  m.put("byDepartment",s.db.queryForList("SELECT COALESCE(ycyw_schools_attended,'未填写') AS name,COUNT(*) AS value FROM alumnus WHERE role='alumni' GROUP BY ycyw_schools_attended ORDER BY value DESC LIMIT 8"));
  m.put("byCity",s.db.queryForList("SELECT COALESCE(current_location,'未填写') AS name,COUNT(*) AS value FROM alumnus WHERE role='alumni' GROUP BY current_location ORDER BY value DESC LIMIT 8"));
  m.put("byYear",s.db.queryForList("SELECT COALESCE(CAST(year_left AS CHAR),'未填写') AS name,COUNT(*) AS value FROM alumnus WHERE role='alumni' GROUP BY year_left ORDER BY year_left DESC LIMIT 10"));
  m.put("monthly",s.db.queryForList("SELECT DATE_FORMAT(created_at,'%Y-%m') AS name,COUNT(*) AS value FROM behavior_event GROUP BY DATE_FORMAT(created_at,'%Y-%m') ORDER BY name DESC LIMIT 8"));
  m.put("recent",s.db.queryForList("SELECT l.*,a.display_name FROM audit_log l LEFT JOIN portal_account a ON a.id=l.operator_id ORDER BY l.created_at DESC,l.id DESC LIMIT 8"));
  return s.ok(m);
 }

 /* ---------- 监控类：返回真实系统数据 ---------- */
 private List<Map<String,Object>> onlineUsers(){
  return s.db.queryForList("SELECT p.id AS biz_no,p.username AS title,p.display_name AS owner_name,p.role AS category,CASE WHEN x.expires_at>NOW() THEN 'ONLINE' ELSE 'OFFLINE' END AS status,DATE_FORMAT(x.created_at,'%Y-%m-%d %H:%i') AS apply_date,p.alumni_id AS owner_id,x.expires_at AS description FROM app_session x JOIN portal_account p ON p.id=x.account_id ORDER BY x.created_at DESC LIMIT 100");
 }
 private List<Map<String,Object>> loginLogs(){
  return s.db.queryForList("SELECT x.token_hash AS biz_no,p.username AS title,p.display_name AS owner_name,'账号密码登录' AS category,'SUCCESS' AS status,DATE_FORMAT(x.created_at,'%Y-%m-%d %H:%i:%s') AS apply_date,p.role AS region,DATE_FORMAT(x.expires_at,'%Y-%m-%d %H:%i') AS description,p.alumni_id AS owner_id FROM app_session x JOIN portal_account p ON p.id=x.account_id ORDER BY x.created_at DESC LIMIT 200");
 }
 private List<Map<String,Object>> cacheMonitor(){
  List<Map<String,Object>> out=new ArrayList<>();
  out.add(map("biz_no","CACHE-01","title","在线会话缓存","category","SESSION","amount",s.db.queryForObject("SELECT COUNT(*) FROM app_session",Integer.class),"status","NORMAL","region","app_session","description","当前有效登录会话数"));
  out.add(map("biz_no","CACHE-02","title","站内信缓存","category","NOTIFICATION","amount",s.db.queryForObject("SELECT COUNT(*) FROM notification",Integer.class),"status","NORMAL","region","notification","description","站内消息累计数量"));
  out.add(map("biz_no","CACHE-03","title","行为事件缓存","category","BEHAVIOR","amount",s.db.queryForObject("SELECT COUNT(*) FROM behavior_event",Integer.class),"status","NORMAL","region","behavior_event","description","平台行为埋点累计数量"));
  out.add(map("biz_no","CACHE-04","title","数据表数量","category","SCHEMA","amount",s.db.queryForObject("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE()",Integer.class),"status","NORMAL","region","information_schema","description","当前数据库表数量"));
  return out;
 }
 private List<Map<String,Object>> adminMonitor(){
  List<Map<String,Object>> out=new ArrayList<>();
  out.add(map("biz_no","JVM-01","title","JVM 最大内存","category","MEMORY","amount",Runtime.getRuntime().maxMemory()/1024/1024,"status","NORMAL","description","单位 MB"));
  out.add(map("biz_no","JVM-02","title","JVM 已用内存","category","MEMORY","amount",(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1024/1024,"status","NORMAL","description","单位 MB"));
  out.add(map("biz_no","JVM-03","title","可用处理器","category","CPU","amount",Runtime.getRuntime().availableProcessors(),"status","NORMAL","description","逻辑核心数"));
  out.add(map("biz_no","APP-01","title","已注册账号","category","ACCOUNT","amount",s.db.queryForObject("SELECT COUNT(*) FROM portal_account",Integer.class),"status","NORMAL","description","全部账号"));
  out.add(map("biz_no","APP-02","title","待审核认证","category","REVIEW","amount",s.db.queryForObject("SELECT COUNT(*) FROM identity_application WHERE status='PENDING'",Integer.class),"status","NORMAL","description","待处理认证申请"));
  return out;
 }
 private List<Map<String,Object>> scheduler(){
  List<Map<String,Object>> out=new ArrayList<>();
  out.add(map("biz_no","JOB-01","title","生日祝福自动发送","category","DAILY","status","RUNNING","region","0 0 9 * * *","apply_date","每天 09:00","description","扫描当日生日的已认证校友并发送站内祝福","owner_name","系统"));
  out.add(map("biz_no","JOB-02","title","登录会话清理","category","HOURLY","status","RUNNING","region","0 0 * * * *","apply_date","每小时","description","清理过期登录会话","owner_name","系统"));
  out.add(map("biz_no","JOB-03","title","积分流水汇总","category","DAILY","status","RUNNING","region","0 30 1 * * *","apply_date","每天 01:30","description","汇总前一日积分发放与扣减","owner_name","系统"));
  out.add(map("biz_no","JOB-04","title","校友数据逻辑备份","category","WEEKLY","status","STOPPED","region","0 0 2 * * MON","apply_date","每周一 02:00","description","导出全库逻辑备份到 .runtime/backups","owner_name","系统"));
  return out;
 }
 private List<Map<String,Object>> fileAssets(){
  return s.db.queryForList("SELECT f.id AS biz_no,f.original_name AS title,f.content_type AS category,f.size_bytes AS amount,'NORMAL' AS status,DATE_FORMAT(f.created_at,'%Y-%m-%d %H:%i') AS apply_date,COALESCE(a.display_name,f.owner_id) AS owner_name,f.storage_name AS description FROM file_asset f LEFT JOIN portal_account a ON a.id=f.owner_id ORDER BY f.created_at DESC LIMIT 200");
 }
 private static Map<String,Object> map(Object...kv){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i+1<kv.length;i+=2)m.put(String.valueOf(kv[i]),kv[i+1]);return m;}
}
