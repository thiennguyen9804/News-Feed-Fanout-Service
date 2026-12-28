package com.example.fanout_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "newsfeed.fanout")
public class FanoutDecisionProperties {
    private long celebrityThreshold = 10000;

}