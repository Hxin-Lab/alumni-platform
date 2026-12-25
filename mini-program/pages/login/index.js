const app=getApp(),config=require('../../config')
Page({data:{register:false,username:'',password:'',displayName:'',busy:false,wechat:config.wechatLogin},
 input(e){this.setData({[e.currentTarget.dataset.key]:e.detail.value})},toggle(){this.setData({register:!this.data.register})},
 async submit(){if(this.data.busy)return;this.setData({busy:true});try{if(this.data.register){await app.request('/portal/register','POST',{username:this.data.username,password:this.data.password,displayName:this.data.displayName});wx.showToast({title:'注册成功，请登录'});this.setData({register:false})}else{app.saveSession(await app.request('/portal/login','POST',{username:this.data.username,password:this.data.password}));wx.reLaunch({url:'/pages/home/index'})}}catch(e){app.error(e)}finally{this.setData({busy:false})}},
 wxLogin(){wx.login({success:async r=>{try{app.saveSession(await app.request('/portal/wechat-login','POST',{code:r.code}));wx.reLaunch({url:'/pages/home/index'})}catch(e){app.error(e)}},fail:app.error})}
})
