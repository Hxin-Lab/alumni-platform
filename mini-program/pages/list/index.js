const app=getApp(),M=require('../../utils/modules')
Page({data:{module:'',title:'',rows:[],all:[],keyword:'',balance:null,creatable:false,mine:false},
 onLoad(o){this.setData({module:o.module||'news',title:M.names[o.module]||'校友服务',mine:o.mine==='true',creatable:['stories','forum','resources','visits','feedback','my-enterprises'].includes(o.module)});wx.setNavigationBarTitle({title:M.names[o.module]||'校友服务'})},
 onShow(){if(app.ensureVerified())this.load();else wx.reLaunch({url:'/pages/home/index'})},
 async load(){try{let path=M.path(this.data.module);if(this.data.mine)path+=(path.includes('?')?'&':'?')+'mine=true';const data=await app.request(path),rows=(Array.isArray(data)?data:data.rows||[]).map(r=>M.normalize(r,this.data.module));this.setData({rows,all:rows,balance:data.balance??null})}catch(e){app.error(e)}},
 search(e){const q=e.detail.value;this.setData({keyword:q,rows:this.data.all.filter(r=>JSON.stringify(r).includes(q))})},
 detail(e){wx.navigateTo({url:'/pages/detail/index?module='+this.data.module+'&id='+encodeURIComponent(e.currentTarget.dataset.id)})},
 create(){wx.navigateTo({url:'/pages/form/index?module='+this.data.module})},
 mine(){this.setData({mine:!this.data.mine});this.load()}
})

