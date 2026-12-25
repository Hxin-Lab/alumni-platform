<script setup>
import {ref,onMounted,onUnmounted} from 'vue'
import {api,perform} from '../api'
const data=ref({}),busy=ref(false),clock=ref('')
let timer
function tick(){clock.value=new Date().toLocaleString('zh-CN',{hour12:false})}
async function load(){busy.value=true;await perform(async()=>{data.value=await api('/business/ext/screen')});busy.value=false}
const cards=[['alumni','校友档案','人'],['verified','已认证校友','人'],['associations','校友组织','个'],['events','校友活动','场'],['contents','平台内容','篇'],['orders','兑换订单','笔'],['pending','待审核认证','项'],['points','累计积分流转','分']]
function bars(rows){const list=(rows||[]).map(r=>({name:typeof r.name==='string'?r.name:'未填写',value:Number(r.value)||0}));const max=Math.max(1,...list.map(x=>x.value));return list.map(x=>({...x,pct:Math.round(x.value/max*100)}))}
onMounted(()=>{tick();timer=setInterval(tick,1000);load()})
onUnmounted(()=>clearInterval(timer))
</script>
<template>
 <div class="screen-page">
  <div class="screen-head"><div><h1>校友服务平台 · 数据大屏</h1><p>实时运营数据总览</p></div><div class="screen-clock"><strong>{{clock.split(' ')[1]||''}}</strong><span>{{clock.split(' ')[0]||''}}</span></div></div>
  <div class="screen-stats"><div v-for="c in cards" :key="c[0]" class="screen-stat"><span>{{c[1]}}</span><strong>{{data[c[0]]??'—'}}</strong><small>{{c[2]}}</small></div></div>
  <div class="screen-grid">
   <section class="panel screen-chart"><h2>学院分布</h2><div v-for="(b,i) in bars(data.byDepartment)" :key="i" class="bar-row"><span class="bar-label">{{b.name}}</span><div class="bar-track"><div class="bar-fill" :style="{width:b.pct+'%'}"/></div><span class="bar-value">{{b.value}}</span></div><p v-if="!bars(data.byDepartment).length" class="muted">暂无数据</p></section>
   <section class="panel screen-chart"><h2>城市分布</h2><div v-for="(b,i) in bars(data.byCity)" :key="i" class="bar-row"><span class="bar-label">{{b.name}}</span><div class="bar-track"><div class="bar-fill bar-teal" :style="{width:b.pct+'%'}"/></div><span class="bar-value">{{b.value}}</span></div><p v-if="!bars(data.byCity).length" class="muted">暂无数据</p></section>
   <section class="panel screen-chart"><h2>毕业届别分布</h2><div v-for="(b,i) in bars(data.byYear)" :key="i" class="bar-row"><span class="bar-label">{{b.name}}</span><div class="bar-track"><div class="bar-fill bar-blue" :style="{width:b.pct+'%'}"/></div><span class="bar-value">{{b.value}}</span></div><p v-if="!bars(data.byYear).length" class="muted">暂无数据</p></section>
   <section class="panel screen-chart"><h2>月度活跃趋势</h2><div v-for="(b,i) in bars(data.monthly).slice().reverse()" :key="i" class="bar-row"><span class="bar-label">{{b.name}}</span><div class="bar-track"><div class="bar-fill bar-orange" :style="{width:b.pct+'%'}"/></div><span class="bar-value">{{b.value}}</span></div><p v-if="!bars(data.monthly).length" class="muted">暂无数据</p></section>
  </div>
  <section class="panel screen-log"><h2>最近操作动态</h2><el-table :data="data.recent||[]" stripe size="small"><el-table-column prop="display_name" label="操作人" width="140"/><el-table-column prop="action" label="操作" width="180"/><el-table-column prop="detail" label="说明" min-width="240" show-overflow-tooltip/><el-table-column label="时间" width="180"><template #default="{row}">{{String(row.created_at||'').replace('T',' ').slice(0,19)}}</template></el-table-column></el-table></section>
 </div>
</template>
