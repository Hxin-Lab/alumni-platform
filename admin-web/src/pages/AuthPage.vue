<script setup>
import {reactive,computed,ref} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {api,saveSession,perform,staff} from '../api'
import {ElMessage} from 'element-plus'
const route=useRoute(),router=useRouter(),register=computed(()=>route.path==='/register'),busy=ref(false)
const form=reactive({username:'',password:'',displayName:''})
async function submit(){if(busy.value)return;busy.value=true;await perform(async()=>{
 if(register.value){await api('/portal/register',{method:'POST',body:form});ElMessage.success('注册成功，请登录后提交学号认证');router.push('/login')}
 else {saveSession(await api('/portal/login',{method:'POST',body:form}));router.push(staff()?'/admin/workspace':'/')}
});busy.value=false}
</script>
<template><div class="auth-layout"><div class="auth-intro"><div class="eyebrow">ALUMNI COMMUNITY</div><h1>连接校友<br>让情谊常在</h1><p>与母校保持联系，与校友分享成长。</p></div><el-card class="auth-card"><h2>{{register?'创建校友账号':'欢迎回来'}}</h2><p class="muted">{{register?'注册后填写学号，由管理员审核校友身份。':'登录重庆文理学院校友服务平台'}}</p><el-form label-position="top" @submit.prevent="submit"><el-form-item v-if="register" label="姓名"><el-input v-model="form.displayName" maxlength="40"/></el-form-item><el-form-item label="账号"><el-input v-model="form.username" placeholder="3至32位字母、数字或下划线" autocomplete="username" maxlength="32"/></el-form-item><el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="至少8位" :autocomplete="register?'new-password':'current-password'"/></el-form-item><el-button type="primary" native-type="submit" :loading="busy" class="wide">{{register?'注册':'登录'}}</el-button></el-form><p class="auth-switch"><router-link :to="register?'/login':'/register'">{{register?'已有账号，去登录':'还没有账号？立即注册'}}</router-link></p></el-card></div></template>
