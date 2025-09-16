package com.nexdew.sum.healthcare.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@EnableWebSecurity
@RequiredArgsConstructor
@EnableGlobalMethodSecurity(prePostEnabled = true,proxyTargetClass = true)
public class WebsecurityConfig  extends WebSecurityConfigurerAdapter {

    private final ObjectMapper objectMapper;

    @Override
    protected void configure(HttpSecurity httpSecurity) throws  Exception{
        httpSecurity.csrf().disable()
                .exceptionHandling().authenticationEntryPoint(authenticationEntryPoint())
                .and()
                .authorizeRequests()
                .antMatchers("/user/signIn").permitAll()
                .antMatchers("/user/signOut").permitAll()
                .antMatchers("/auth/signup/**").permitAll()
                .antMatchers("/user/password/otp/**").permitAll()
                .antMatchers("/user/password/forget").permitAll()
                .antMatchers("/assets/**").permitAll()
                .antMatchers("/**").permitAll()
                .anyRequest().authenticated();
        //TODO: ALLOW SWAGGER URLS
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint(){
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)->{
            Map<String, String> rsp = new HashMap<>();
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            rsp.put("responseCode", HttpStatus.UNAUTHORIZED.value() + "");
            rsp.put("responseMessage", ex.getMessage());
            response.setContentType("application/json;charset=UTF=8");
            response.getWriter().write(objectMapper.writeValueAsString(rsp));
            response.getWriter().flush();
            response.getWriter().close();

        };
    }

    @Bean
    public PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(10); }


}
