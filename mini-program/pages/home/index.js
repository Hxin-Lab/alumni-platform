const app=getApp()
Page({data:{user:null,verified:false,activities:[],chapters:[],news:[],shortcuts:[{key:'news',name:'资讯',icon:'news'},{key:'stories',name:'文理校友',icon:'alumni'},{key:'events',name:'活动',icon:'event'},{key:'card',name:'校友卡',icon:'card'}]},
 onShow(){this.load()},async load(){try{const home=await app.request('/portal/home');try{await app.refresh()}catch{}this.setData({activities:home.activities,chapters:home.chapters,news:home.news||[],user:app.globalData.user,verified:!!app.verified()})}catch(e){app.error(e)}},
 login(){wx.navigateTo({url:'/pages/login/index'})},verify(){if(!app.globalData.user)return this.login();wx.navigateTo({url:'/pages/verify/index'})},
 open(e){if(!app.ensureVerified())return;const m=e.currentTarget.dataset.module;if(m==='card')return wx.navigateTo({url:'/pages/card/index'});wx.navigateTo({url:'/pages/list/index?module='+m})},
 detail(e){if(!app.ensureVerified())return;wx.navigateTo({url:'/pages/detail/index?module='+e.currentTarget.dataset.module+'&id='+e.currentTarget.dataset.id})},
 account(){wx.reLaunch({url:'/pages/account/index'})}
})