const app=getApp(),M=require('../../utils/modules')
const labels={title:'标题',body:'内容',detail:'活动介绍',name:'名称',description:'介绍',chinese_name:'姓名',department:'学院',current_location:'城市',year_left:'毕业年份',email:'邮箱',contact_number:'联系方式',industry:'行业',city:'城市',contact:'企业联络方式',website:'网站',salary:'薪酬',enterprise_name:'企业',visit_school:'返校校区',visit_day:'返校日期',visit_type:'返校类型',review_note:'审核说明',remark:'备注',product_name:'礼品',quantity:'数量',total_points:'所用积分',receiver_name:'收货人',receiver_address:'地址',carrier:'物流公司',tracking_no:'运单号'}
Page({data:{module:'',id:'',record:{},fields:[],comments:[],education:[],employment:[],messages:[],text:'',replyTo:'',replyName:'',members:[],status:'',mine:false,canRespond:false,myStatus:''},
 onLoad(o){this.setData({module:o.module,id:o.id});wx.setNavigationBarTitle({title:M.names[o.module]||'详情'})},
 onShow(){if(app.ensureVerified())this.load()},
 async load(){try{const m=this.data.module,id=this.data.id;let row
 if(M.content[m])row=await app.request('/business/content/'+id)
 else if(m==='directory')row=await app.request('/business/directory/'+id)
 else if(m==='events')row=await app.request('/business/events/'+id)
 else if(m==='feedback')row=await app.request('/business/feedback/'+id)
 else{const list=await app.request(M.path(m));row=(Array.isArray(list)?list:list.rows||[]).find(r=>String(r.id||r.uuid||r.alumni_id||r.visit_uuid)===String(id))}
 if(!row)throw Error('记录不存在')
 this.setData({record:row,fields:Object.keys(labels).filter(k=>row[k]!==null&&row[k]!==undefined&&row[k]!=='').map(k=>({label:labels[k],value:String(row[k])})),comments:row.comments||[],education:row.education||[],employment:row.employment||[],messages:row.messages||[],status:M.status[row.my_participation?.[0]?.status||row.my_status||row.status]||row.status||'',myStatus:row.my_participation?.[0]?.status||'',mine:row.applicant_id===app.globalData.user.alumni_id,canRespond:row.target_id===app.globalData.user.alumni_id&&row.status==='PENDING'})
 if(m==='notifications'&&!row.read_at)await app.request('/business/notifications/'+id+'/read','POST')
 }catch(e){app.error(e)}},
 input(e){this.setData({text:e.detail.value})},replyComment(e){this.setData({replyTo:e.currentTarget.dataset.id,replyName:e.currentTarget.dataset.name})},clearReply(){this.setData({replyTo:'',replyName:''})},
 async showMembers(){try{this.setData({members:await app.request('/business/associations/'+this.data.id+'/members')})}catch(e){app.error(e)}},
 openBusiness(){const link=this.data.record.link||'',types={NEWS:'news',ANNOUNCEMENT:'announcements',STORY:'stories',POST:'forum',RESOURCE:'resources'},part=link.split('/').pop().split('?')[0];if(link.includes('verification'))return wx.navigateTo({url:'/pages/verify/index'});const module=types[part]||part,allowed=Object.keys(M.names);if(!allowed.includes(module))return;const record=link.includes('?record=')?link.split('?record=')[1]:'';wx.navigateTo({url:record?'/pages/detail/index?module='+module+'&id='+encodeURIComponent(record):'/pages/list/index?module='+module})},
 async comment(){try{await app.request('/business/content/'+this.data.id+'/comments','POST',{body:this.data.text,parent_id:this.data.replyTo});this.setData({text:'',replyTo:'',replyName:''});await this.load()}catch(e){app.error(e)}},
 async react(e){try{await app.request('/business/content/'+this.data.id+'/reaction','POST',{kind:e.currentTarget.dataset.kind,active:true});wx.showToast({title:'操作成功'})}catch(e){app.error(e)}},
 report(){wx.showModal({title:'举报内容',editable:true,placeholderText:'请输入举报原因',success:async r=>{if(!r.confirm)return;try{await app.request('/business/content/'+this.data.id+'/report','POST',{reason:r.content});wx.showToast({title:'举报已提交'})}catch(e){app.error(e)}}})},
 async exchangeContact(){try{await app.request('/business/exchanges','POST',{target_id:this.data.id});wx.showToast({title:'交换申请已发送',icon:'none'})}catch(e){app.error(e)}},
 async respond(e){try{await app.request('/business/exchanges/'+this.data.id+'/respond','POST',{status:e.currentTarget.dataset.status});await this.load()}catch(e){app.error(e)}},
 async join(){try{await app.request('/business/associations/'+this.data.id+'/join','POST');wx.showToast({title:'入会申请已提交',icon:'none'});await this.load()}catch(e){app.error(e)}},
 async signup(){try{await app.request('/business/events/'+this.data.id+'/signup','POST');wx.showToast({title:'报名已提交'});await this.load()}catch(e){app.error(e)}},
 async cancelSignup(){try{await app.request('/business/events/'+this.data.id+'/cancel','POST');await this.load()}catch(e){app.error(e)}},
 checkin(){wx.showModal({title:'活动签到',editable:true,placeholderText:'请输入现场签到码',success:async r=>{if(r.confirm)await this.sendCheckin(r.content)}})},
 scan(){wx.scanCode({onlyFromCamera:false,success:async r=>this.sendCheckin(r.result),fail:()=>{}})},
 async sendCheckin(code){try{await app.request('/business/events/'+this.data.id+'/checkin','POST',{code});wx.showToast({title:'签到成功'});await this.load()}catch(e){app.error(e)}},
 evaluate(){wx.showModal({title:'活动评价',editable:true,placeholderText:'分享你的活动体验',success:async r=>{if(!r.confirm)return;try{await app.request('/business/events/'+this.data.id+'/feedback','POST',{rating:5,feedback:r.content});wx.showToast({title:'感谢反馈'})}catch(e){app.error(e)}}})},
 exchange(){wx.navigateTo({url:'/pages/form/index?module=exchange&product='+this.data.id})},
 async orderAction(e){try{await app.request('/business/orders/'+this.data.id+'/status','POST',{status:e.currentTarget.dataset.status});await this.load()}catch(e){app.error(e)}},
 async reply(){try{await app.request('/business/feedback/'+this.data.id+'/reply','POST',{body:this.data.text});this.setData({text:''});await this.load()}catch(e){app.error(e)}},
 edit(){wx.navigateTo({url:'/pages/form/index?module='+this.data.module+'&id='+this.data.id})},
 job(){wx.navigateTo({url:'/pages/form/index?module=jobs&enterprise='+this.data.id})},
 onShareAppMessage(){if(M.content[this.data.module])app.request('/business/content/'+this.data.id+'/reaction','POST',{kind:'SHARE',active:true}).catch(()=>{});return {title:this.data.record.title||this.data.record.name||'校友服务',path:'/pages/detail/index?module='+this.data.module+'&id='+this.data.id}}
})
