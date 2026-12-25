const app=getApp(),config=require('../../config')
Page({data:{base:{},education:[],employment:[],form:{},privacy:{contact:'EXCHANGE',education:'PUBLIC',employment:'PUBLIC',signature:'',avatar_file_id:''},privacyLabels:{contact:'同意交换后可见',education:'认证校友可见',employment:'认证校友可见'},avatar:''},
 onShow(){if(app.ensureVerified())this.load()},
 async load(){try{const p=await app.request('/portal/profile'),privacy=await app.request('/business/privacy');this.setData({base:p.base,education:p.education,employment:p.employment,form:{email:p.base.email||'',contactNumber:p.base.contact_number||'',city:p.base.current_location||'',birthday:p.base.birthday||''},privacy:{...this.data.privacy,...privacy}});this.updatePrivacyLabels()}catch(e){app.error(e)}},
 input(e){this.setData({['form.'+e.currentTarget.dataset.key]:e.detail.value})},signature(e){this.setData({'privacy.signature':e.detail.value})},
 experience(e){this.setData({[e.currentTarget.dataset.list+'['+e.currentTarget.dataset.index+'].'+e.currentTarget.dataset.key]:e.detail.value})},
 addEducation(){this.setData({education:[...this.data.education,{university_college:'',degree:'本科',major:'',graduation_year:''}]})},
 addEmployment(){this.setData({employment:[...this.data.employment,{company_organization:'',job_title:'',industry:'',country_region:''}]})},
 remove(e){const key=e.currentTarget.dataset.list,rows=this.data[key].slice();rows.splice(e.currentTarget.dataset.index,1);this.setData({[key]:rows})},
 updatePrivacyLabels(){const p=this.data.privacy,labels={PUBLIC:'认证校友可见',PRIVATE:'仅自己可见',EXCHANGE:'同意交换后可见'};this.setData({privacyLabels:{contact:labels[p.contact],education:labels[p.education],employment:labels[p.employment]}})},
 privacy(e){const key=e.currentTarget.dataset.key,values=key==='contact'?['PUBLIC','PRIVATE','EXCHANGE']:['PUBLIC','PRIVATE'];wx.showActionSheet({itemList:values.map(x=>({PUBLIC:'认证校友可见',PRIVATE:'仅自己可见',EXCHANGE:'同意交换后可见'})[x]),success:r=>{this.setData({['privacy.'+key]:values[r.tapIndex]});this.updatePrivacyLabels()}})},
 avatar(){wx.chooseImage({count:1,sizeType:['compressed'],success:r=>{wx.uploadFile({url:config.baseUrl+'/business/files',filePath:r.tempFilePaths[0],name:'file',header:{Authorization:'Bearer '+wx.getStorageSync('token')},success:response=>{try{const result=JSON.parse(response.data);if(result.code!==0)throw Error(result.msg);this.setData({'privacy.avatar_file_id':result.data.id,avatar:r.tempFilePaths[0]})}catch(e){app.error(e)}},fail:app.error})}})},
 async save(){try{await app.request('/portal/profile','PUT',this.data.form);await app.request('/business/privacy','PUT',this.data.privacy);await app.request('/business/profile/experiences','PUT',{education:this.data.education,employment:this.data.employment});wx.showToast({title:'资料已保存'})}catch(e){app.error(e)}},
 async logout(){try{await app.request('/portal/logout','POST')}catch{}wx.removeStorageSync('token');wx.removeStorageSync('user');app.globalData.user=null;wx.reLaunch({url:'/pages/home/index'})}
})
