<script setup>
import {computed,ref,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {session,api,clearSession,perform,statusLabel} from './api'
import {centers,names,can} from './config'
const groupIcons={
 '工作空间':'M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z',
 '审批中心':'M6 3h9l3 3v15H6zM9 9h6M9 13h6M9 17h4',
 '校友管理':'M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM2 21c0-4 3-6 7-6s7 2 7 6M17 11a3 3 0 1 0 0-6M18 15c2 1 3 3 3 5',
 '内容管理':'M5 3h11l3 3v15H5zM8 9h8M8 13h8M8 17h5',
 '活动管理':'M4 5h16v16H4zM4 10h16M9 3v4M15 3v4',
 '小程序管理':'M7 3h10a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2zM10 18h4',
 '校园通行':'M3 21h18M5 21V8l7-5 7 5v13M10 21v-6h4v6',
 '系统管理':'M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM19 12l2-1-2-3-2 1-2-1V5h-4v2l-2 1-2-1-2 3 2 1v2l-2 1 2 3 2-1 2 1v2h4v-2l2-1 2 1 2-3-2-1z',
 '系统监控':'M3 3h18v12H3zM8 20h8M12 15v5M6 7h3M12 7h6M6 11h6',
 '工作流':'M4 5h5v5H4zM15 5h5v5h-5zM9 7h6M7 10v7h10v-7'
}
const route=useRoute(),router=useRouter()
const admin=computed(()=>route.path.startsWith('/admin'))
const title=computed(()=>names[route.params.module]||'校友服务')
const expandedGroup=ref('')
watch(()=>route.params.module, module=>{expandedGroup.value=centers.find(group=>group.items.some(item=>item[0]===module))?.name||'工作空间'},{immediate:true})
const visibleGroups=computed(()=>centers.filter(group=>group.items.some(item=>can(item[2],session.user))))
function toggleGroup(name){expandedGroup.value=expandedGroup.value===name?'':name}
async function logout(){await perform(()=>api('/portal/logout',{method:'POST'}));clearSession();router.push('/')}
</script>
<template>
 <div :class="['app-shell',{management:admin}]">
  <aside v-if="admin" class="sidebar">
   <div class="brand"><span class="seal">校</span><div>重庆文理学院<small>校友信息化管理系统</small></div></div>
   <nav><section v-for="group in visibleGroups" :key="group.name" class="nav-group">
    <button class="nav-group-toggle" :class="{'group-open':expandedGroup===group.name}" :aria-expanded="expandedGroup===group.name" @click="toggleGroup(group.name)"><span class="nav-label"><svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true"><path :d="groupIcons[group.name]"/></svg>{{group.name}}</span><span class="group-chevron" :class="{'is-open':expandedGroup===group.name}">›</span></button>
    <div v-show="expandedGroup===group.name" class="nav-children"><template v-for="item in group.items" :key="item[0]"><router-link v-if="can(item[2],session.user)" :to="'/admin/'+item[0]">{{item[1]}}</router-link></template></div>
   </section></nav><div class="sidebar-foot"><div class="foot-links"><router-link to="/admin/workspace">工作台</router-link><router-link to="/">校友首页</router-link><a href="javascript:;" @click="logout">退出</a></div><small>校友事务管理平台</small></div>
  </aside>
  <div class="main-shell">
   <header v-if="!admin" class="topbar"><div class="brand"><span class="seal">校</span><router-link to="/">重庆文理学院校友服务平台</router-link></div>
    <div class="topbar-right"><div class="header-actions"><template v-if="session.user"><span>{{session.user.display_name}}</span><el-tag size="small">{{statusLabel(session.user.status)}}</el-tag><el-button text @click="logout">退出</el-button></template><template v-else><router-link to="/login">登录</router-link><el-button type="primary" @click="router.push('/register')">注册认证</el-button></template></div></div>
   </header>
   <main :class="admin?'workspace':'member-main'"><router-view/></main>
  </div>
 </div>
</template>

