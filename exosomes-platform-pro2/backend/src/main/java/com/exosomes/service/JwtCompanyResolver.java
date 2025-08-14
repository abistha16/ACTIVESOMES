package com.exosomes.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtCompanyResolver {
  public Long companyId(Authentication auth){
    if(auth==null) return null;
    Object principal = auth.getPrincipal();
    if(principal instanceof Jwt jwt){
      Object claim = jwt.getClaims().getOrDefault("company_id", null);
      if(claim instanceof Integer i) return i.longValue();
      if(claim instanceof Long l) return l;
      if(claim instanceof String s) try { return Long.parseLong(s);} catch(Exception ignored){}
    }
    return null;
  }

  public String email(Authentication auth){
    if(auth==null) return null;
    Object principal = auth.getPrincipal();
    if(principal instanceof Jwt jwt){
      return (String) jwt.getClaims().getOrDefault("email","unknown@unknown");
    }
    return "unknown@unknown";
  }
}
