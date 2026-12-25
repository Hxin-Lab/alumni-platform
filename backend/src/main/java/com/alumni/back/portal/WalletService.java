package com.alumni.back.portal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class WalletService {
 private final BusinessSupport s;
 public WalletService(BusinessSupport s){this.s=s;}
 @Transactional public long balance(String alumni){s.db.update("INSERT IGNORE INTO points_wallet(alumni_id,balance) VALUES(?,0)",alumni);return s.db.queryForObject("SELECT balance FROM points_wallet WHERE alumni_id=?",Long.class,alumni);}
 @Transactional public void change(String alumni,long amount,String code,String business,String key,String description){
  s.db.update("INSERT IGNORE INTO points_wallet(alumni_id,balance) VALUES(?,0)",alumni);
  long before=s.db.queryForObject("SELECT balance FROM points_wallet WHERE alumni_id=? FOR UPDATE",Long.class,alumni);
  if(s.db.queryForObject("SELECT COUNT(*) FROM points_ledger WHERE idempotency_key=?",Integer.class,key)>0)return;
  if(amount==0)return;if(before+amount<0)s.bad("积分不足");
  s.db.update("UPDATE points_wallet SET balance=balance+? WHERE alumni_id=?",amount,alumni);
  s.db.update("INSERT INTO points_ledger(id,alumni_id,amount,balance_after,rule_code,business_id,idempotency_key,description) VALUES(?,?,?,?,?,?,?,?)",s.uid(),alumni,amount,before+amount,code,business,key,description);
 }
 @Transactional public void award(String alumni,String code,String business,String key,String description){
  var rules=s.db.queryForList("SELECT * FROM points_rule WHERE code=? AND enabled=TRUE",code);
  if(rules.isEmpty())return;var rule=rules.get(0);int limit=((Number)rule.get("daily_limit")).intValue();
  if(limit>0&&s.db.queryForObject("SELECT COUNT(*) FROM points_ledger WHERE alumni_id=? AND rule_code=? AND amount>0 AND DATE(created_at)=CURDATE()",Integer.class,alumni,code)>=limit)return;
  change(alumni,((Number)rule.get("amount")).longValue(),code,business,key,description);
 }
}
