const app=getApp(),M=require('../../utils/modules')
Page({data:{user:null,history:[],studentNo:'',applicantName:'',note:'',canSubmit:false,statusLabel:''},
 onShow(){this.load()},async load(){try{await app.refresh();const history=await app.request('/portal/verification'),u=app.globalData.user;this.setData({user:u,history:history.map(x=>({...x,label:M.status[x.status]||x.status})),canSubmit:['UNVERIFIED','REJECTED'].includes(u.status),statusLabel:M.status[u.status],studentNo:history[0]?.student_no||'',applicantName:history[0]?.applicant_name||u.display_name})}catch(e){app.error(e)}},
 input(e){this.setData({[e.currentTarget.dataset.key]:e.detail.value})},async submit(){try{await app.request('/portal/verification','POST',{studentNo:this.data.studentNo,applicantName:this.data.applicantName,note:this.data.note});wx.showToast({title:'申请已提交'});await this.load()}catch(e){app.error(e)}}
})
