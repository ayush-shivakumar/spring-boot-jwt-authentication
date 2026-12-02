package com.ayush.jwt_auth_project.redis;

import com.ayush.jwt_auth_project.exceptionHandler.RedisException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RedisTokenBucketService {

    private final  StringRedisTemplate redisTemplate;

    private final DefaultRedisScript<Long> defaultRedisScript;

    public RedisTokenBucketService(StringRedisTemplate redisTemplate,
                                   @Qualifier("RedisTokenBucketScript")DefaultRedisScript<Long> defaultRedisScript){
        this.redisTemplate=redisTemplate;
        this.defaultRedisScript=defaultRedisScript;
    }


    public boolean allowRequestLUA(String email) {

        String key = "rate_limit:" + email;

        try {
            Long result = redisTemplate.execute(
                    defaultRedisScript,
                    List.of(key),
                    String.valueOf(5),
                    String.valueOf(10000),
                    String.valueOf(System.currentTimeMillis())
            );

            return Long.valueOf(1L).equals(result);

        } catch (RedisSystemException ex) {
            log.error("Redis failure during rate-limit check.", ex);

            throw new RedisException(ex);
        }
    }

}
