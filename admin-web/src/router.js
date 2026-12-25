import {createRouter,createWebHistory} from 'vue-router'
import {session,staff,refresh} from './api'
import {ElMessage} from 'element-plus'
const router=createRouter({history:createWebHistory(),routes:[
 {path:'/',component:()=>import('./pages/HomePage.vue')},
 {path:'/login',component:()=>import('./pages/AuthPage.vue')},
 {path:'/register',component:()=>import('./pages/AuthPage.vue')},
 {path:'/alumni/verification',component:()=>import('./pages/IdentityPage.vue')},
 {path:'/alumni/profile',component:()=>import('./pages/ProfilePage.vue')},
 {path:'/alumni/card',component:()=>import('./pages/CardPage.vue')},
 {path:'/admin/:module',component:()=>import('./pages/ModulePage.vue')},
 {path:'/service/:module',component:()=>import('./pages/BusinessPage.vue')},
 {path:'/:pathMatch(.*)*',redirect:'/'}
]})
router.beforeEach(async to=>{
 if(['/','/login','/register'].includes(to.path))return true
 try{await refresh()}catch(error){ElMessage.error(error.message);return '/login'}
 if(!session.user)return '/login'
 if(to.path==='/alumni/verification')return true
 if(to.path.startsWith('/admin')&&!staff()){ElMessage.warning('无管理权限');return '/'}
 if(!staff()&&session.user.status!=='VERIFIED'){ElMessage.warning('请先完成身份认证');return '/'}
 return true
})
export default router
