import {reactive} from 'vue'
import {ElMessage} from 'element-plus'
let cached=null
try{cached=JSON.parse(sessionStorage.getItem('user_info')||'null')}catch{}
export const session=reactive({user:cached})
export const staff=()=>!!session.user?.permissions?.length
export function maskPhone(value){const s=String(value??'');return s.length>=7?s.slice(0,3)+'****'+s.slice(-4):s}
export function maskIdCard(value){const s=String(value??'');return s.length>=8?s.slice(0,3)+'*'.repeat(Math.max(4,s.length-7))+s.slice(-4):s}
export function saveSession(data){session.user=data.user;sessionStorage.setItem('user_info',JSON.stringify(data.user));sessionStorage.setItem('alumni_token',data.token)}
export function clearSession(){session.user=null;sessionStorage.removeItem('user_info');sessionStorage.removeItem('alumni_token')}
export async function api(path,options={}){
 const headers={...options.headers}
 const token=sessionStorage.getItem('alumni_token');if(token)headers.Authorization='Bearer '+token
 let body=options.body
 if(body&&!(body instanceof FormData)){headers['Content-Type']='application/json';body=JSON.stringify(body)}
 const response=await fetch('/api'+path,{...options,headers,body})
 if(options.blob){if(!response.ok)throw Error('下载失败');return response.blob()}
 const result=await response.json()
 if(!response.ok||result.code!==0){if(response.status===401&&path!='/portal/login')clearSession();const error=Error(result.msg||result.message||'请求失败');error.status=response.status;throw error}
 return result.data
}
export async function refresh(){if(!sessionStorage.getItem('alumni_token'))return;saveSession(await api('/portal/me'))}
export async function perform(action,done){try{const value=await action();if(done)await done(value);return value}catch(error){ElMessage.error(error.message)}}
export function download(blob,name){const url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000)}
export const labels={UNVERIFIED:'未认证',PENDING:'待审核',VERIFIED:'已认证',REJECTED:'已驳回',APPROVED:'已通过',FROZEN:'已冻结',PUBLISHED:'已发布',OFFLINE:'已下架',ARCHIVED:'已归档',ACCEPTED:'已同意',REVOKED:'已撤销',OPEN:'待处理',PROCESSING:'处理中',RESOLVED:'已处理',SUBMITTED:'待审核',READY:'待发货',SHIPPED:'已发货',COMPLETED:'已完成',CANCELLED:'已取消',ON_SALE:'已上架',OFF_SALE:'已下架',CHECKED_IN:'已签到',LEFT:'已退出',ENABLED:'已启用',DISABLED:'已停用',ACTIVE:'正常',DRAFT:'草稿',CLOSED:'已关闭',USED:'已使用',UNUSED:'未使用',EXPIRED:'已过期',NORMAL:'正常',RUNNING:'运行中',STOPPED:'已停止',SUCCESS:'成功',FAILED:'失败',ONLINE:'在线'}
export const statusLabel=value=>labels[value]||value||'—'
export const dateLabel=value=>value?String(value).replace('T',' ').replace(/\.\d+.*$/,'').slice(0,19):'—'
