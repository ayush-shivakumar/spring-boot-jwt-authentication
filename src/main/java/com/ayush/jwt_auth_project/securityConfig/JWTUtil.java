package com.ayush.jwt_auth_project.securityConfig;

import com.ayush.jwt_auth_project.DTO.JWTDTO.TokenResponse;
import com.ayush.jwt_auth_project.DTO.authDTO.LoginRequest;
import com.ayush.jwt_auth_project.customConfig.JwtConfigProperties;
import com.ayush.jwt_auth_project.customConfig.SHAHashUtil;
import com.ayush.jwt_auth_project.exceptionHandler.NotAValidJWTTokenException;
import com.ayush.jwt_auth_project.exceptionHandler.RedisException;
import com.ayush.jwt_auth_project.exceptionHandler.TokenExpiredException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class JWTUtil {

    private final JwtConfigProperties jwtProperties;
    private final String secret;
    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> sessionDetailsScript;
    private final DefaultRedisScript<Long> setNewRefreshTokenHash;
    private final DefaultRedisScript<Long> validatingRefreshTokenScript;


    public JWTUtil(JwtConfigProperties jwtProperties,
                   StringRedisTemplate redisTemplate,
                   @Qualifier("SessionDetailsScript") DefaultRedisScript<Long> sessionDetailsScript,
                   @Qualifier("SetNewRefreshTokenHashInSession") DefaultRedisScript<Long> setNewRefreshTokenHash,
                   @Qualifier("ValidatingRefreshTokenScript") DefaultRedisScript<Long> validatingRefreshTokenScript){

        this.jwtProperties=jwtProperties;
        secret= jwtProperties.getSecret();
        this.redisTemplate=redisTemplate;
        this.sessionDetailsScript=sessionDetailsScript;
        this.setNewRefreshTokenHash=setNewRefreshTokenHash;
        this.validatingRefreshTokenScript=validatingRefreshTokenScript;
    }

    public Boolean parseAndAuthenticate(String token,String requestURI){

        Claims claims=extractClaims(token);
        String sessionId =claims.get("sessionId", String.class);

        String tokenType = claims.get("tokenType", String.class);

        if (sessionId == null || tokenType == null) {
            throw new NotAValidJWTTokenException("Invalid token claims");
        }

        if (requestURI.equals("/auth/logout")
                && !tokenType.equals("ACCESS")) {
            throw new NotAValidJWTTokenException(
                    "Access token required");
        }

        if (requestURI.equals("/auth/pass")
                && !tokenType.equals("ACCESS")) {
            throw new NotAValidJWTTokenException(
                    "Access token required");
        }

        if (requestURI.equals("/auth/refresh")
                && !tokenType.equals("REFRESH")) {
            throw new NotAValidJWTTokenException(
                    "Refresh token required");
        }


        return Boolean.TRUE.equals(redisTemplate.hasKey(sessionId));

    }


    public String extractUserName(Claims claims) {
        return claims.getSubject();
    }
    public long extractId(Claims claims){
        return Long.parseLong(claims.getId());
    }

    public String extractUserEmail(@Nonnull Claims claims) {
        return claims.getSubject();
    }

    public boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(Date.from(Instant.now()));
    }

    public Claims extractClaims(String token){

        Claims claims=null;

        try{
            claims=Jwts.parserBuilder()
                  .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes()))
                  .build()
                  .parseClaimsJws(token)
                  .getBody();
        }catch (ExpiredJwtException ex){
            throw new TokenExpiredException("token is expired");
        }

        return claims;

    }

    public ResponseEntity<TokenResponse> generateAccessTokenAndRefreshToken(com.ayush.jwt_auth_project.DTO.authDTO.LoginRequest loginRequest, Long id){
        String sessionId=UUID.randomUUID().toString();

        return new ResponseEntity<>(
                new TokenResponse(
                        generateAccessToken( loginRequest, id,sessionId,null),
                        generateRefreshToken(loginRequest,id,sessionId)
                ),
                HttpStatus.OK);
    }

    public String generateAccessToken(LoginRequest loginRequest, Long id, String sessionId,Long inSeconds) {
        Instant setExpire=null;
        Instant now=Instant.now();

        if(inSeconds==null){
            setExpire=Instant.now().plus(Duration.ofMinutes(15));

        }else {
            Instant standardExpiration=now.plus(Duration.ofMinutes(15));
            Instant maxTTLForRefreshTokenAS=now.plus(Duration.ofSeconds(inSeconds));

            if(standardExpiration.isBefore(maxTTLForRefreshTokenAS)){
                setExpire=standardExpiration;

            }else{
                setExpire=maxTTLForRefreshTokenAS;
            }
        }


        return Jwts.builder()
                .setClaims(Map.of("tokenType", "ACCESS","sessionId",sessionId))
                .setId(id + "")
                .setSubject(loginRequest.email())
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(setExpire))
                .compact();

    }

    public String generateRefreshToken(LoginRequest loginRequest, Long id,String sessionId) {

        Instant now=Instant.now();
        Instant expirationDate=now.plus(Duration.ofDays(7));

        String refreshToken=Jwts.builder()
                .setClaims(Map.of("tokenType", "REFRESH","sessionId",sessionId))
                .setId(id + "")
                .setSubject(loginRequest.email())
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .setIssuedAt(new Date())
                .setExpiration(Date.from(expirationDate))
                .compact();


        try{
            redisTemplate.execute(
                    sessionDetailsScript,

                    // KEYS
                    List.of(sessionId),

                    // ARGV
                    "" + id,
                    loginRequest.email(),
                    SHAHashUtil.sha256(refreshToken),
                    "" + Duration.between(now, expirationDate).getSeconds()
            );
        }catch (RedisSystemException ex){
            log.error("Failed to create refresh-token session in Redis.", ex);

            throw new RedisException(ex.getCause());
        }

        return refreshToken;
    }

    public ResponseEntity<TokenResponse> validateRefreshToken( String refreshToken) {
        Claims claims=extractClaims(refreshToken);

        String userEmail=extractUserEmail(claims);
        Long userId=extractId(claims);

        String sessionID=(String) claims.get("sessionId");
        Long inSeconds=null;

        try {
            inSeconds = redisTemplate.execute(
                    validatingRefreshTokenScript,
                    List.of(sessionID),
                    SHAHashUtil.sha256(refreshToken)
            );

        } catch (RedisSystemException ex) {
            log.error("Redis failure while validating a refresh-token session.", ex);

            throw new RedisException(ex.getCause());
        }

        String newAccessToken=generateAccessToken(
                new LoginRequest(userEmail,null), userId, sessionID,inSeconds);

        String newRefresh=generateRefreshToken(
                new LoginRequest(userEmail,null), userId, sessionID);


        try {
            redisTemplate.execute(
                    setNewRefreshTokenHash,
                    List.of(sessionID),
                    SHAHashUtil.sha256(newRefresh)
            );

        } catch (RedisSystemException ex) {
            log.error("Failed to update the refresh-token hash in Redis.", ex);

            throw new RedisException(ex.getCause());
        }

        return new ResponseEntity<>(
                new TokenResponse(newAccessToken,newRefresh),
                HttpStatus.OK
        );
    }


}