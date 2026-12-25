CREATE TABLE IF NOT EXISTS alumnus (
 alumni_id VARCHAR(64) PRIMARY KEY, salutation VARCHAR(32), first_name VARCHAR(100), last_name VARCHAR(100), chinese_name VARCHAR(100), email VARCHAR(200), contact_number VARCHAR(64), id_card VARCHAR(32), wechat_id VARCHAR(100), correspondence_address VARCHAR(500), current_location VARCHAR(100), zoho_alumni_number VARCHAR(100), affiliation VARCHAR(32) DEFAULT 'Alumni', ycyw_schools_attended VARCHAR(500), study_period_start VARCHAR(32), study_period_end VARCHAR(32), last_school_day VARCHAR(32), year_left INT, marital_status VARCHAR(32), show_year_left BOOLEAN DEFAULT FALSE, show_tertiary_university BOOLEAN DEFAULT FALSE, show_tertiary_major BOOLEAN DEFAULT FALSE, show_career_company BOOLEAN DEFAULT FALSE, show_job_title BOOLEAN DEFAULT FALSE, show_industry BOOLEAN DEFAULT FALSE, show_country BOOLEAN DEFAULT FALSE, password VARCHAR(255), update_time DATETIME DEFAULT CURRENT_TIMESTAMP, role VARCHAR(32) DEFAULT 'alumni', tag_ids VARCHAR(1000), region VARCHAR(100), state INT DEFAULT 0, birthday VARCHAR(32), openid VARCHAR(128)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS admin (
 id VARCHAR(64) PRIMARY KEY, accessible_schools VARCHAR(1000) DEFAULT '', alumni_info_management_permission INT DEFAULT 0, alumni_info_review_permission INT DEFAULT 0, chapter_review_permission INT DEFAULT 0, activity_management_permission INT DEFAULT 0, tag_management_permission INT DEFAULT 0, email_template_permission INT DEFAULT 0, data_analysis_permission INT DEFAULT 0, permission_management_permission INT DEFAULT 0, campus_visit_record_permission INT DEFAULT 0, created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS tertiary_information (
 id VARCHAR(64) PRIMARY KEY, alumni_id VARCHAR(64) NOT NULL, university_college VARCHAR(200), degree VARCHAR(100), major VARCHAR(200), graduation_year VARCHAR(32), country_region VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS carrer_information (
 id VARCHAR(64) PRIMARY KEY, alumni_id VARCHAR(64) NOT NULL, company_organization VARCHAR(200), job_title VARCHAR(100), industry VARCHAR(100), country_region VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS tag (
 id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, description TEXT, color VARCHAR(32), created_time DATETIME DEFAULT CURRENT_TIMESTAMP, updated_time DATETIME DEFAULT CURRENT_TIMESTAMP, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS chapter (
 tag_id INT PRIMARY KEY, alumni_id VARCHAR(64), status VARCHAR(32) DEFAULT 'pending', total INT DEFAULT 0, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS chapter_application (
 id VARCHAR(64) PRIMARY KEY, tag_id INT NOT NULL, alumni_id VARCHAR(64) NOT NULL, status VARCHAR(32) DEFAULT 'PENDING', apply_time DATETIME DEFAULT CURRENT_TIMESTAMP, review_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS activity (
 uuid VARCHAR(64) PRIMARY KEY, name VARCHAR(200) NOT NULL, activity_date DATE, signup_start DATE, signup_end DATE, detail LONGTEXT, cover_url VARCHAR(1000), link VARCHAR(1000), qrcode_url VARCHAR(1000), venue VARCHAR(300), signup_total INT DEFAULT 100, signup_actual INT DEFAULT 0, created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS activity_required_fields (
 activity_uuid VARCHAR(64) PRIMARY KEY, wechat_id_required BOOLEAN DEFAULT FALSE, address_required BOOLEAN DEFAULT FALSE, current_location_required BOOLEAN DEFAULT FALSE, companions_required BOOLEAN DEFAULT FALSE, payment_proof_required BOOLEAN DEFAULT FALSE, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS activity_registration (
 alumni_id VARCHAR(64) NOT NULL, activity_uuid VARCHAR(64) NOT NULL, salutation VARCHAR(32), first_name VARCHAR(100), last_name VARCHAR(100), chinese_name VARCHAR(100), email VARCHAR(200), contact_number VARCHAR(64), wechat_id VARCHAR(100), correspondence_address VARCHAR(500), current_location VARCHAR(100), companions INT DEFAULT 0, payment_proof VARCHAR(1000), created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(alumni_id,activity_uuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS visit_record (
 visit_uuid VARCHAR(64) PRIMARY KEY, alumni_id VARCHAR(64) NOT NULL, chinese_name VARCHAR(100), current_location VARCHAR(100), contact_number VARCHAR(64), visit_school VARCHAR(200), visit_day DATE, visit_time VARCHAR(32), status VARCHAR(32) DEFAULT 'PENDING', remark TEXT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS email_template (
 id VARCHAR(64) PRIMARY KEY, template_name VARCHAR(200), content LONGTEXT, target_type VARCHAR(64), theme VARCHAR(300), create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS portal_account (
 id VARCHAR(64) PRIMARY KEY, username VARCHAR(64) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL, display_name VARCHAR(100) NOT NULL, role VARCHAR(32) NOT NULL DEFAULT 'alumni', status VARCHAR(32) NOT NULL DEFAULT 'UNVERIFIED', alumni_id VARCHAR(64) UNIQUE, created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(alumni_id) REFERENCES alumnus(alumni_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS identity_application (
 id VARCHAR(64) PRIMARY KEY, account_id VARCHAR(64) NOT NULL, student_no VARCHAR(64) NOT NULL, applicant_name VARCHAR(100) NOT NULL, supplementary_note VARCHAR(1000), status VARCHAR(32) NOT NULL DEFAULT 'PENDING', reject_reason VARCHAR(1000), reviewer_id VARCHAR(64), submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP, reviewed_at DATETIME, INDEX idx_application_account(account_id,submitted_at), FOREIGN KEY(account_id) REFERENCES portal_account(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS alumni_card (
 id VARCHAR(64) PRIMARY KEY, alumni_id VARCHAR(64) NOT NULL UNIQUE, card_no VARCHAR(64) NOT NULL UNIQUE, status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE', issued_at DATETIME DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(alumni_id) REFERENCES alumnus(alumni_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS audit_log (
 id VARCHAR(64) PRIMARY KEY, operator_id VARCHAR(64), action VARCHAR(100), business_id VARCHAR(64), detail VARCHAR(1000), created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS app_role (code VARCHAR(32) PRIMARY KEY, name VARCHAR(100) NOT NULL, scope_type VARCHAR(32) NOT NULL DEFAULT 'SELF', permission_codes TEXT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS account_scope (account_id VARCHAR(64) PRIMARY KEY, association_id INT NOT NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS community_content (id VARCHAR(64) PRIMARY KEY, content_type VARCHAR(32) NOT NULL, title VARCHAR(200) NOT NULL, body TEXT, category VARCHAR(100), author_id VARCHAR(64) NOT NULL, association_id INT, enterprise_id VARCHAR(64), cover_file_id VARCHAR(64), status VARCHAR(32) DEFAULT 'PENDING', review_note VARCHAR(1000), view_count INT DEFAULT 0, created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP, INDEX idx_content_type(content_type,status)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS community_comment (id VARCHAR(64) PRIMARY KEY, content_id VARCHAR(64) NOT NULL, account_id VARCHAR(64) NOT NULL, parent_id VARCHAR(64), body VARCHAR(2000), status VARCHAR(32) DEFAULT 'PUBLISHED', created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS content_reaction (id VARCHAR(64) PRIMARY KEY, content_id VARCHAR(64) NOT NULL, account_id VARCHAR(64) NOT NULL, kind VARCHAR(20) NOT NULL, created_at DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE(content_id,account_id,kind)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS content_report (id VARCHAR(64) PRIMARY KEY, content_id VARCHAR(64) NOT NULL, comment_id VARCHAR(64), reporter_id VARCHAR(64), reason VARCHAR(1000), status VARCHAR(32) DEFAULT 'PENDING', handle_note VARCHAR(1000), handler_id VARCHAR(64), created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS profile_preferences (alumni_id VARCHAR(64) PRIMARY KEY, avatar_file_id VARCHAR(64), signature VARCHAR(300), privacy_json TEXT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS contact_exchange (id VARCHAR(64) PRIMARY KEY, applicant_id VARCHAR(64) NOT NULL, target_id VARCHAR(64) NOT NULL, status VARCHAR(32) DEFAULT 'PENDING', created_at DATETIME DEFAULT CURRENT_TIMESTAMP, responded_at DATETIME, INDEX idx_exchange_pair(applicant_id,target_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS association_extra (association_id INT PRIMARY KEY, association_type VARCHAR(32), region VARCHAR(100), description TEXT, contact VARCHAR(200)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS association_membership (id VARCHAR(64) PRIMARY KEY, association_id INT NOT NULL, alumni_id VARCHAR(64) NOT NULL, status VARCHAR(32) DEFAULT 'PENDING', position_name VARCHAR(100) DEFAULT '会员', joined_at DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE(association_id,alumni_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS event_meta (event_id VARCHAR(64) PRIMARY KEY, association_id INT, organizer_id VARCHAR(64), review_required BOOLEAN DEFAULT FALSE, visibility VARCHAR(32) DEFAULT 'VERIFIED', status VARCHAR(32) DEFAULT 'PUBLISHED', checkin_code VARCHAR(64)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS event_participation (id VARCHAR(64) PRIMARY KEY, event_id VARCHAR(64) NOT NULL, alumni_id VARCHAR(64) NOT NULL, status VARCHAR(32) DEFAULT 'APPROVED', checked_in_at DATETIME, rating INT, feedback VARCHAR(2000), submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE(event_id,alumni_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS feedback_ticket (id VARCHAR(64) PRIMARY KEY, account_id VARCHAR(64) NOT NULL, title VARCHAR(200), body VARCHAR(3000), status VARCHAR(32) DEFAULT 'OPEN', created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS feedback_message (id VARCHAR(64) PRIMARY KEY, ticket_id VARCHAR(64) NOT NULL, account_id VARCHAR(64) NOT NULL, body VARCHAR(3000), created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS enterprise (id VARCHAR(64) PRIMARY KEY, owner_id VARCHAR(64) NOT NULL, name VARCHAR(200) NOT NULL, industry VARCHAR(100), city VARCHAR(100), description TEXT, contact VARCHAR(200), website VARCHAR(500), status VARCHAR(32) DEFAULT 'PENDING', review_note VARCHAR(1000), created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS enterprise_member (id VARCHAR(64) PRIMARY KEY, enterprise_id VARCHAR(64) NOT NULL, account_id VARCHAR(64) NOT NULL, member_role VARCHAR(32) DEFAULT 'MANAGER', UNIQUE(enterprise_id,account_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS job_post (id VARCHAR(64) PRIMARY KEY, enterprise_id VARCHAR(64) NOT NULL, publisher_id VARCHAR(64) NOT NULL, title VARCHAR(200), city VARCHAR(100), salary VARCHAR(100), description TEXT, status VARCHAR(32) DEFAULT 'PENDING', created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS points_rule (code VARCHAR(32) PRIMARY KEY, name VARCHAR(100), amount INT NOT NULL, enabled BOOLEAN DEFAULT TRUE, daily_limit INT DEFAULT 0) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS points_wallet (alumni_id VARCHAR(64) PRIMARY KEY, balance BIGINT NOT NULL DEFAULT 0) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS points_ledger (id VARCHAR(64) PRIMARY KEY, alumni_id VARCHAR(64) NOT NULL, amount BIGINT NOT NULL, balance_after BIGINT NOT NULL, rule_code VARCHAR(32), business_id VARCHAR(64), idempotency_key VARCHAR(150) NOT NULL UNIQUE, description VARCHAR(500), created_at DATETIME DEFAULT CURRENT_TIMESTAMP, INDEX idx_points_owner(alumni_id,created_at)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS gift_product (id VARCHAR(64) PRIMARY KEY, name VARCHAR(200) NOT NULL, category VARCHAR(100), description TEXT, cover_file_id VARCHAR(64), points_price INT NOT NULL, stock INT NOT NULL DEFAULT 0, per_person_limit INT DEFAULT 0, status VARCHAR(32) DEFAULT 'ON_SALE', created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS exchange_order (id VARCHAR(64) PRIMARY KEY, order_no VARCHAR(64) NOT NULL UNIQUE, alumni_id VARCHAR(64) NOT NULL, product_id VARCHAR(64) NOT NULL, product_name VARCHAR(200) NOT NULL, unit_points INT NOT NULL, quantity INT NOT NULL, total_points BIGINT NOT NULL, receiver_name VARCHAR(100), receiver_phone VARCHAR(64), receiver_address VARCHAR(500), status VARCHAR(32) DEFAULT 'SUBMITTED', carrier VARCHAR(100), tracking_no VARCHAR(100), review_note VARCHAR(1000), request_key VARCHAR(64) NOT NULL, created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE(alumni_id,request_key)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS inventory_ledger (id VARCHAR(64) PRIMARY KEY, product_id VARCHAR(64) NOT NULL, amount INT NOT NULL, business_id VARCHAR(64), idempotency_key VARCHAR(150) NOT NULL UNIQUE, created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS notification (id VARCHAR(64) PRIMARY KEY, account_id VARCHAR(64) NOT NULL, title VARCHAR(200), body VARCHAR(2000), link VARCHAR(300), read_at DATETIME, dedupe_key VARCHAR(200) UNIQUE, created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS system_setting (setting_key VARCHAR(100) PRIMARY KEY, setting_value TEXT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS file_asset (id VARCHAR(64) PRIMARY KEY, owner_id VARCHAR(64) NOT NULL, original_name VARCHAR(255), storage_name VARCHAR(100), content_type VARCHAR(100), size_bytes BIGINT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS behavior_event (id VARCHAR(64) PRIMARY KEY, account_id VARCHAR(64), action VARCHAR(100), business_id VARCHAR(64), created_at DATETIME DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS portal_external_identity (provider VARCHAR(32) NOT NULL, external_id VARCHAR(128) NOT NULL, account_id VARCHAR(64) NOT NULL, PRIMARY KEY(provider,external_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT IGNORE INTO app_role VALUES ('admin','系统管理员','ALL','*'),('association_admin','校友会管理员','ASSOCIATION','content.manage,association.manage,event.manage'),('alumni','普通校友','SELF','');
INSERT IGNORE INTO points_rule VALUES ('VERIFY','首次认证通过',20,TRUE,0),('EVENT_CHECKIN','活动签到',10,TRUE,0),('PROFILE','首次完善资料',5,TRUE,0);
INSERT IGNORE INTO system_setting VALUES ('site.name','重庆文理学院校友服务平台'),('birthday.template','{name}，生日快乐！愿母校的祝福常伴左右。'),('content.require_review','true');

CREATE TABLE IF NOT EXISTS app_session(token_hash VARCHAR(64) PRIMARY KEY,account_id VARCHAR(64) NOT NULL,expires_at DATETIME NOT NULL,created_at DATETIME DEFAULT CURRENT_TIMESTAMP,INDEX idx_session_account(account_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ext_item (
 id VARCHAR(64) PRIMARY KEY, module VARCHAR(64) NOT NULL, biz_no VARCHAR(64), title VARCHAR(300), category VARCHAR(100), owner_name VARCHAR(100), owner_id VARCHAR(64), amount DECIMAL(14,2), status VARCHAR(32) DEFAULT 'PENDING', apply_date VARCHAR(32), region VARCHAR(200), description VARCHAR(2000), remark VARCHAR(2000), created_at DATETIME DEFAULT CURRENT_TIMESTAMP, updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, KEY idx_module(module), KEY idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS account_department_scope(account_id VARCHAR(64) PRIMARY KEY,department VARCHAR(500) NOT NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
