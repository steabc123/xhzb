package com.xhzb.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.Set;

@SpringBootTest
public class RedisTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    public void operateString() {
        redisTemplate.opsForValue().set("welcome", "Hello SpringBoot 若依");
        System.out.println(redisTemplate.opsForValue().get("welcome"));

        // counter 是持久化在 Redis 里的 key，上次运行后会残留旧值，先清零
//        redisTemplate.delete("counter");

        long counter = redisTemplate.opsForValue().increment("counter");
        System.out.println(counter);

        counter = redisTemplate.opsForValue().increment("counter", 3);
        System.out.println(counter);

        counter = redisTemplate.opsForValue().decrement("counter");
        System.out.println(counter);

        counter = redisTemplate.opsForValue().decrement("counter", 2);
        System.out.println(counter);
    }

    @Test
    public void operateHash() {
        redisTemplate.opsForHash().put("car:info", "name", "问界");
        redisTemplate.opsForHash().put("car:info", "price", "300000");
        redisTemplate.opsForHash().put("car:info", "sales", "100");

        Set<Object> keys = redisTemplate.opsForHash().keys("car:info");
        keys.forEach(System.out::println);

        List<Object> values = redisTemplate.opsForHash().values("car:info");
        values.forEach(System.out::println);

    }

    @Test
    public void operateList() {
        redisTemplate.opsForList().leftPushAll("queue:list", "a", "b", "c", "d", "c","d");
        List<String> range =  redisTemplate.opsForList().range("queue:list", 0, -1);
        range.forEach(System.out::println);


        System.out.println("-----------------");
        String result =  redisTemplate.opsForList().rightPop("queue:list");
        System.out.println(result);

        result =  redisTemplate.opsForList().rightPop("queue:list");
        System.out.println(result);
    }

    @Test
    public void operateSet() {
        redisTemplate.opsForSet().add("brand:set", "vivo","iphone","huawei","xiaomi","vivo","huawei" );
        Long size = redisTemplate.opsForSet().size("brand:set");
        System.out.println(size);

        Set<String> members = redisTemplate.opsForSet().members("brand:set");
        members.forEach(System.out::println);

        Long result =  redisTemplate.opsForSet().remove("brand:set", "iphone","xiaomi");
        System.out.println(result);
    }

    @Test
    public void operateZset() {
        redisTemplate.opsForZSet().add("app:downloads:rank", "qq", 100);
        redisTemplate.opsForZSet().add("app:downloads:rank", "wechat", 200);
        redisTemplate.opsForZSet().add("app:downloads:rank", "weibo", 300);
        redisTemplate.opsForZSet().add("app:downloads:rank", "taobao", 150);
        redisTemplate.opsForZSet().add("app:downloads:rank", "weibo", 20);


        Set<String> set = redisTemplate.opsForZSet().reverseRange("app:downloads:rank", 0, -1);
        set.forEach(System.out::println);

        Double score = redisTemplate.opsForZSet().incrementScore("app:downloads:rank", "weibo", 200);
        System.out.println(score);

        Long size = redisTemplate.opsForZSet().size("app:downloads:rank");
        System.out.println(size);

        Long result = redisTemplate.opsForZSet().remove("app:downloads:rank", "taobao", "weibo");
        System.out.println(result);
    }
}