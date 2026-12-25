package com.alumni.back.portal;
import org.springframework.stereotype.Component;import org.springframework.boot.ApplicationRunner;import org.springframework.boot.ApplicationArguments;import org.springframework.jdbc.core.JdbcTemplate;
@Component public class SchemaUpgrade implements ApplicationRunner{
 private final JdbcTemplate db;public SchemaUpgrade(JdbcTemplate db){this.db=db;}
 private void column(String table,String name,String definition){if(db.queryForObject("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=? AND column_name=?",Integer.class,table,name)==0)db.execute("ALTER TABLE "+table+" ADD COLUMN "+name+" "+definition);}
 public void run(ApplicationArguments args){
 db.execute("CREATE TABLE IF NOT EXISTS account_department_scope(account_id VARCHAR(64) PRIMARY KEY,department VARCHAR(500) NOT NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
 db.execute("CREATE TABLE IF NOT EXISTS ext_item(id VARCHAR(64) PRIMARY KEY,module VARCHAR(64) NOT NULL,biz_no VARCHAR(64),title VARCHAR(300),category VARCHAR(100),owner_name VARCHAR(100),owner_id VARCHAR(64),amount DECIMAL(14,2),status VARCHAR(32) DEFAULT 'PENDING',apply_date VARCHAR(32),region VARCHAR(200),description VARCHAR(2000),remark VARCHAR(2000),created_at DATETIME DEFAULT CURRENT_TIMESTAMP,updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,KEY idx_module(module),KEY idx_status(status)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
 column("alumnus","archived","BOOLEAN NOT NULL DEFAULT FALSE");
 column("alumnus","id_card","VARCHAR(32)");
 column("association_extra","department","VARCHAR(500)");
 column("community_content","is_top","BOOLEAN NOT NULL DEFAULT FALSE");column("community_content","sort_order","INT NOT NULL DEFAULT 0");column("community_content","featured_alumni_id","VARCHAR(64)");
 column("visit_record","visit_type","VARCHAR(100) DEFAULT '个人返校'");column("visit_record","event_id","VARCHAR(64)");column("visit_record","review_note","VARCHAR(2000)");
 db.update("INSERT IGNORE INTO app_role(code,name,scope_type,permission_codes) VALUES('department_admin','学院管理员','DEPARTMENT','alumni.manage,identity.review,content.manage,association.manage,event.manage,analytics.view')");
 db.update("INSERT IGNORE INTO app_role(code,name,scope_type,permission_codes) VALUES('association_reviewer','组织审核员','ALL','association.review')");
 db.update("INSERT IGNORE INTO app_role(code,name,scope_type,permission_codes) VALUES('association_admin','校友会管理员','ASSOCIATION','content.manage,association.manage,event.manage')");
 db.update("INSERT IGNORE INTO system_setting(setting_key,setting_value) VALUES('card.background','#145e94'),('card.title','电子校友卡')");
 }
}