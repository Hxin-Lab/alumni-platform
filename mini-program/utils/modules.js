const content={news:'NEWS',announcements:'ANNOUNCEMENT',stories:'STORY',forum:'POST',resources:'RESOURCE',faq:'FAQ'}
const names={news:'校园新闻',announcements:'校友会公告',stories:'校友风采',directory:'校友通讯录',associations:'校友组织',forum:'互动交流',events:'校友活动',visits:'返校预约',feedback:'意见反馈',enterprises:'校友企业',resources:'资源共享','my-enterprises':'我的企业',jobs:'招聘岗位',points:'我的积分',gifts:'文创礼品',orders:'我的兑换',notifications:'消息中心',exchanges:'联系方式交换',faq:'常见问题'}
const paths={'my-enterprises':'enterprises?mine=true'}
const entries=Object.entries(names).filter(([k])=>!['jobs','faq'].includes(k)).map(([key,name])=>({key,name}))
const status={UNVERIFIED:'未认证',PENDING:'待审核',VERIFIED:'已认证',REJECTED:'已驳回',APPROVED:'已通过',ACCEPTED:'已同意',REVOKED:'已撤销',PUBLISHED:'已发布',SUBMITTED:'待审核',READY:'待发货',SHIPPED:'已发货',COMPLETED:'已完成',CANCELLED:'已取消',CHECKED_IN:'已签到',OPEN:'待处理',PROCESSING:'处理中',RESOLVED:'已处理'}
function path(key){return content[key]?'/business/content?type='+content[key]:'/business/'+(paths[key]||key)}
function normalize(row,key){return {...row,_id:row.id||row.uuid||row.alumni_id||row.visit_uuid,_title:row.title||row.name||row.chinese_name||row.product_name||row.applicant_name||(key==='points'?row.description:'业务记录'),_summary:row.department||row.venue||row.city||row.body||row.receiver_address||row.description||'',_status:status[row.status]||status[row.my_status]||row.status||'',_date:String(row.created_at||row.activity_date||row.visit_day||'').replace('T',' ').slice(0,16)}}
module.exports={content,names,entries,status,path,normalize}
