package com.ayush.jwt_auth_project.securityConfig;

import com.ayush.jwt_auth_project.exceptionHandler.JWTTokenException;
import com.ayush.jwt_auth_project.exceptionHandler.SessionNotFoundException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JWTFilter extends OncePerRequestFilter {

    public JWTFilter(JWTUtil jwtUtil){
        this.jwtUtil=jwtUtil;
    }

    private final JWTUtil jwtUtil;
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try{

            String authHeader=request.getHeader("Authorization");

            String token=null;

            if(authHeader!=null && authHeader.startsWith("Bearer ")){
                token=authHeader.substring(7);
            }else{
                filterChain.doFilter(request,response);
                return;
            }
            if(!jwtUtil.parseAndAuthenticate(token,request.getRequestURI())){
                throw new SessionNotFoundException("session expired or user already logged out");
            }

            Authentication auth=new UsernamePasswordAuthenticationToken(token,null, List.of());

            SecurityContextHolder.getContext().setAuthentication(auth);

            filterChain.doFilter(request,response);

        }catch (JWTTokenException ex){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"error\":\""+ex.getMessage()+"\"}"
            );
            return;
        }

    }
}
