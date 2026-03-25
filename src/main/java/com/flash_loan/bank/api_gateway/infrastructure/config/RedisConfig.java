package com.flash_loan.bank.api_gateway.infrastructure.config;

import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, ProductSummary> reactiveRedisTemplate(ReactiveRedisConnectionFactory factory) {
        Jackson2JsonRedisSerializer<ProductSummary> serializer = new Jackson2JsonRedisSerializer<>(ProductSummary.class);
        RedisSerializationContext.RedisSerializationContextBuilder<String, ProductSummary> builder =
                RedisSerializationContext.newSerializationContext(new StringRedisSerializer());
        RedisSerializationContext<String, ProductSummary> context = builder.value(serializer).build();
        return new ReactiveRedisTemplate<>(factory, context);
    }
}
