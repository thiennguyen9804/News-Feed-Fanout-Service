package com.example.fanout_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Setter
@Getter
@ConfigurationProperties(prefix = "fanout.rabbitmq")
public class FanoutRabbitProperties {
    private String deliveryQueue;
    private Duration confirmTimeout;

}