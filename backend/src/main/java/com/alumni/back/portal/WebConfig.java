package com.alumni.back.portal;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.context.annotation.Configuration;import org.springframework.web.servlet.config.annotation.*;import jakarta.servlet.http.*;import org.springframework.web.server.ResponseStatusException;import com.fasterxml.jackson.databind.ObjectMapper;import java.util.*;
@Configuration
public class WebConfig implements WebMvcConfigurer {
 private final PortalSecurity auth;private final RoleAccess roles;private final ObjectMapper json;
 public WebConfig(PortalSecurity auth,RoleAccess roles,ObjectMapper json){this.auth=auth;this.roles=roles;this.json=json;}
 @Override public void addInterceptors(InterceptorRegistry registry){registry.addInterceptor(new HandlerInterceptor(){
 public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler)throws Exception{
  if("OPTIONS".equals(req.getMethod()))return true;
  String token=req.getHeader("Authorization");if(token!=null&&token.startsWith("Bearer "))token=token.substring(7);
  try{
   var a=auth.authenticate(token);req.setAttribute("portalAccount",a);req.setAttribute("Authorization",token);
   String path=req.getRequestURI();
   if(path.equals("/api/portal/me")||path.equals("/api/portal/logout")||path.equals("/api/portal/verification"))return true;
   if(!roles.staff(a)&&!"VERIFIED".equals(a.get("status")))throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"请先认证，目前仅可浏览主页");
   return true;
  }catch(ResponseStatusException e){res.setStatus(e.getStatusCode().value());res.setContentType("application/json;charset=UTF-8");json.writeValue(res.getWriter(),Map.of("code",e.getStatusCode().value(),"msg",e.getReason()));return false;}
 }}).addPathPatterns("/api/**").excludePathPatterns("/api/portal/home","/api/portal/login","/api/portal/register","/api/portal/wechat-login","/api/health");}
 @Override public void addCorsMappings(CorsRegistry r){r.addMapping("/api/**").allowedOrigins("http://127.0.0.1:5186","http://localhost:5186").allowedMethods("GET","POST","PUT","DELETE","OPTIONS").allowedHeaders("*");}
}
