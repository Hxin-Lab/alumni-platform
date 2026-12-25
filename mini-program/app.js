const config=require('./config')
App({
 globalData:{user:wx.getStorageSync('user')||null},
 request(path,method='GET',data){return new Promise((resolve,reject)=>wx.request({url:config.baseUrl+path,method,data,header:{'Content-Type':'application/json',Authorization:'Bearer '+(wx.getStorageSync('token')||'')},success:r=>{if(r.statusCode>=200&&r.statusCode<300&&r.data.code===0)resolve(r.data.data);else{if(r.statusCode===401){wx.removeStorageSync('token');this.globalData.user=null}reject(Error(r.data.msg||'请求失败'))}},fail:()=>reject(Error('无法连接服务，请确认本地后端已启动'))}))},
 async refresh(){if(!wx.getStorageSync('token'))return null;const data=await this.request('/portal/me');this.saveSession(data);return data.user},
 saveSession(data){wx.setStorageSync('token',data.token);wx.setStorageSync('user',data.user);this.globalData.user=data.user},
 verified(){return this.globalData.user&&(this.globalData.user.status==='VERIFIED'||this.globalData.user.permissions?.length)},
 ensureVerified(){if(this.verified())return true;wx.showToast({title:'请先完成校友身份认证',icon:'none'});return false},
 error(e){wx.showToast({title:e.message||'操作失败',icon:'none',duration:2500})}
})
