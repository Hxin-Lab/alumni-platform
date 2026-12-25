<script setup>
import {ref,onMounted} from 'vue'
import {useRouter} from 'vue-router'
import {session,api,perform,refresh,statusLabel} from '../api'
import {memberEntries} from '../config'
const router=useRouter(),home=ref({activities:[],chapters:[]})
const allowed=()=>session.user?.status==='VERIFIED'||session.user?.permissions?.length
onMounted(async()=>{await perform(async()=>{home.value=await api('/portal/home');if(sessionStorage.getItem('alumni_token'))await refresh()})})
</script>
<template>
 <section class="hero"><div class="eyebrow">ALUMNI COMMUNITY</div><h1>母校与你，一直相连</h1><p>相聚、交流、成长。从这里，续写我们的校友情谊。</p><div class="hero-actions"><el-button type="primary" size="large" @click="router.push(session.user?'/alumni/verification':'/register')">{{allowed()?'查看认证身份':'申请校友认证'}}</el-button><el-button v-if="allowed()" size="large" @click="router.push('/alumni/card')">我的校友卡</el-button></div></section>
 <el-alert v-if="!allowed()" :title="session.user?'当前状态：'+statusLabel(session.user.status)+'。认证通过后可使用校友服务。':'欢迎浏览主页。登录并完成学号认证后，即可使用校友服务。'" type="info" :closable="false" show-icon class="space-bottom"/>
 <section class="panel"><div class="section-heading"><h2>校友服务</h2><router-link v-if="allowed()" to="/alumni/profile">个人资料 →</router-link></div><div class="entry-grid"><button v-for="(entry,index) in memberEntries" :key="entry[0]" class="service-entry" :disabled="!allowed()" @click="router.push('/service/'+entry[0])"><span class="entry-icon">{{String(index+1).padStart(2,'0')}}</span><span>{{entry[1]}}</span><span class="entry-arrow">›</span></button></div></section>
 <div class="two-columns"><section class="panel"><h2>近期活动</h2><div v-for="item in home.activities" :key="item.uuid" class="preview-row"><div><strong>{{item.name}}</strong><p class="muted">{{item.venue}}</p></div><span>{{String(item.activity_date||'').slice(0,10)}}</span></div><el-empty v-if="!home.activities.length" description="暂无活动"/></section><section class="panel"><h2>校友组织</h2><div v-for="org in home.chapters" :key="org.tag_id" class="preview-row"><strong>{{org.name}}</strong><span class="muted">{{org.total||0}} 位成员</span></div><el-empty v-if="!home.chapters.length" description="暂无组织"/></section></div>
 <footer class="page-footer">重庆文理学院 · 校友服务平台</footer>
</template>
