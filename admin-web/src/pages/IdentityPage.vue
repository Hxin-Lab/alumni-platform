<script setup>
import {ref,reactive,onMounted,computed} from 'vue'
import {api,session,perform,refresh,statusLabel,dateLabel} from '../api'
import {ElMessage} from 'element-plus'
const history=ref([]),busy=ref(false),form=reactive({studentNo:'',applicantName:session.user?.display_name||'',note:''})
const canSubmit=computed(()=>['UNVERIFIED','REJECTED'].includes(session.user?.status))
async function load(){await refresh();history.value=await api('/portal/verification');if(history.value[0]){form.studentNo=history.value[0].student_no;form.applicantName=history.value[0].applicant_name}}
onMounted(()=>perform(load))
async function submit(){if(busy.value)return;busy.value=true;await perform(async()=>{await api('/portal/verification',{method:'POST',body:form});ElMessage.success('认证申请已提交');await load()});busy.value=false}
</script>
<template><div class="narrow"><h1>校友身份认证</h1><p class="muted">填写本人在校学号和姓名，由管理员核验。审核通过后开放校友服务。</p><el-alert :title="'当前状态：'+statusLabel(session.user?.status)" :type="session.user?.status==='VERIFIED'?'success':'info'" :closable="false"/><section v-if="canSubmit" class="panel"><h2>{{session.user?.status==='REJECTED'?'修改资料并重新申请':'提交认证申请'}}</h2><el-form label-position="top" @submit.prevent="submit"><el-form-item label="在校学号"><el-input v-model="form.studentNo" maxlength="64"/></el-form-item><el-form-item label="真实姓名"><el-input v-model="form.applicantName" maxlength="100"/></el-form-item><el-form-item label="补充说明"><el-input v-model="form.note" type="textarea" :rows="3" maxlength="1000"/></el-form-item><el-button type="primary" native-type="submit" :loading="busy">提交管理员审核</el-button></el-form></section><section class="panel"><h2>申请记录</h2><el-table :data="history"><el-table-column prop="student_no" label="学号"/><el-table-column prop="applicant_name" label="姓名"/><el-table-column label="状态"><template #default="{row}">{{statusLabel(row.status)}}</template></el-table-column><el-table-column prop="reject_reason" label="驳回原因" min-width="180"/><el-table-column label="提交时间" min-width="170"><template #default="{row}">{{dateLabel(row.submitted_at)}}</template></el-table-column></el-table></section></div></template>
