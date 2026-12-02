package com.ayush.jwt_auth_project.customConfig;

import com.ayush.jwt_auth_project.securityConfig.JWTFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class CustomConfig {


    @Bean
    public SecurityFilterChain config(HttpSecurity http, JWTFilter jwtFilter) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(request ->
                        request.requestMatchers("/auth/refresh", "/auth/logout").authenticated()
                                .anyRequest().permitAll()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
        return http.build();
    }




    @Bean
    public StringRedisTemplate redisTemplate(RedisConnectionFactory factory){
        return new StringRedisTemplate(factory);
    }


    @Bean("Encoder")
    public BCryptPasswordEncoder encoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean("RedisTokenBucketScript")
    public DefaultRedisScript<Long> incrementScript(){

        String script= """
                local key=KEYS[1];
                local capacity=tonumber(ARGV[1]);
                local refill_Interval=tonumber(ARGV[2]);
                local now=tonumber(ARGV[3]);
                
                local token=tonumber(redis.call("HGET",key,"token"));
                local lastRefill=tonumber(redis.call("HGET",key,"lastRefill"))
                
                if token == nil then
                    token=capacity;
                    lastRefill=now;
                end
                
                local diff=now-lastRefill;
                local interval=math.floor(diff/refill_Interval);
                
                if interval > 0 then                
                    token = math.min(token + interval, capacity);
              
                    lastRefill = now;
                end
                
                if token >0 then 
                    token=token-1;
                    redis.call("HSET",key,"token",token);
                    redis.call("HSET",key,"lastRefill",lastRefill);
                    redis.call("EXPIRE",key,3600);
                    return 1;
                end
                
                redis.call("EXPIRE",key,3600);
                return 0;
                
                """;

        return new DefaultRedisScript<>(script, Long.class);
    }



    // jwt token and sessions management
    @Bean("SessionDetailsScript")
    public DefaultRedisScript<Long> sessionDetailsScript(){
        String script= """
                local sessionID = KEYS[1];
           
                local userID = ARGV[1];
                local userEmail = ARGV[2];
                local refreshTokenHash = ARGV[3];
                local expirationTime = tonumber(ARGV[4]);
        
                redis.call("HSET", sessionID, "userID", userID);
               
                redis.call("HSET", sessionID, "userEmail", userEmail);
                
                redis.call("HSET", sessionID, "refreshTokenHash", refreshTokenHash);
                redis.call("HSET", sessionID, "revoked", "false");        
                redis.call("EXPIRE", sessionID, expirationTime);
                
                return 1;
                """;

        return new DefaultRedisScript<>(script, Long.class);
    }

    @Bean("ValidatingRefreshTokenScript")
    public DefaultRedisScript<Long> validatingRefreshTokenScript(){

        String script= """
                local sessionId=KEYS[1];
                local requestHashedToken=ARGV[1];
                
                local isTokenExists=redis.call("EXISTS",sessionId);
                
                if isTokenExists == false then 
                   return redis.error_reply("session expired. login again!");
                end
                
                local actualHashedToken=redis.call("HGET",sessionId,"refreshTokenHash");
                
                if requestHashedToken ~= actualHashedToken then 
                    return redis.error_reply("you have already used this refresh token to get new access token and refresh token");
                end
                
                local isTokenRevoked=redis.call("HGET",sessionId,"revoked");
                
                if isTokenRevoked == "true" then 
                    return redis.error_reply("session has already revoked (already logged out)");
                end
                
                return tonumber(redis.call("TTL",sessionId));
                
                
                """;

        return new DefaultRedisScript<>(script, Long.class);
    }

    @Bean("SetNewRefreshTokenHashInSession")
    public DefaultRedisScript<Long> setNewRefreshTokenHash(){
        String script= """
                local sessionId=KEYS[1];
                local newHashedRefreshToken=ARGV[1];
                
                local isSessionExists=redis.call("EXISTS",sessionId);
                
                if isSessionExists == 0 then
                    return redis.error_reply("session no longer exists, user already logged out");
                end
                
                redis.call("HSET",sessionId,"refreshTokenHash",newHashedRefreshToken);
                
                return 1;
                
                """;

        return new DefaultRedisScript<>(script, Long.class);
    }
}
