const app=getApp(),M=require('../../utils/modules')
const F=(key,label,type='input',options)=>({key,label,type,options})
const defs={
 stories:[F('title','标题'),F('category','分类'),F('body','校友事迹','textarea')],
 forum:[F('title','标题'),F('category','话题'),F('body','交流内容','textarea')],
 resources:[F('title','资源标题'),F('category','资源类型','picker',['求职','创业','合作','学习']),F('body','资源说明','textarea')],
 visits:[F('visit_school','返校校区'),F('visit_type','返校类型','picker',['个人返校','集体返校','活动返校']),F('event_id','关联活动编号（可选）'),F('visit_day','返校日期','date'),F('visit_time','时段','picker',['MORNING','AFTERNOON']),F('remark','返校说明','textarea')],
 feedback:[F('title','问题标题'),F('body','详细内容','textarea')],
 'my-enterprises':[F('name','企业名称'),F('industry','行业'),F('city','城市'),F('description','企业介绍','textarea'),F('contact','公开联络方式'),F('website','企业网站')],
 jobs:[F('title','岗位名称'),F('city','工作城市'),F('salary','薪酬范围'),F('description','岗位说明','textarea')],
 exchange:[F('quantity','兑换数量','number'),F('receiver_name','收货人'),F('receiver_phone','联系电话'),F('receiver_address','收货地址','textarea')]
}
Page({data:{module:'',id:'',fields:[],form:{},busy:false},
 async onLoad(o){const module=o.module||'feedback',form={id:o.id||'',quantity:1,request_key:Date.now()+'-'+Math.random().toString(16).slice(2),receiver_name:app.globalData.user?.display_name||'',product_id:o.product||'',enterprise_id:o.enterprise||'',visit_time:'MORNING',visit_type:'个人返校'};if(M.content[module])form.content_type=M.content[module];this.setData({module,id:o.id||'',fields:defs[module]||[],form});wx.setNavigationBarTitle({title:module==='exchange'?'积分兑换':(M.names[module]||'填写资料')});if(o.id){try{const list=await app.request(M.path(module));const row=list.find(r=>r.id===o.id);if(row)this.setData({form:{...form,...row}})}catch(e){app.error(e)}}},
 input(e){const key=e.currentTarget.dataset.key;this.setData({['form.'+key]:e.currentTarget.dataset.type==='number'?Number(e.detail.value):e.detail.value})},
 pick(e){const field=this.data.fields.find(f=>f.key===e.currentTarget.dataset.key);this.setData({['form.'+field.key]:field.type==='date'?e.detail.value:field.options[Number(e.detail.value)]})},
 async submit(){if(this.data.busy)return;this.setData({busy:true});try{let path;if(M.content[this.data.module])path='/business/content';else path='/business/'+({'my-enterprises':'enterprises',exchange:'orders'}[this.data.module]||this.data.module);await app.request(path,'POST',this.data.form);wx.showToast({title:'提交成功'});wx.navigateBack()}catch(e){app.error(e)}finally{this.setData({busy:false})}}
})
