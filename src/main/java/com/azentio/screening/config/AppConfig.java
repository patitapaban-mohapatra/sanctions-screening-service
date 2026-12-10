package com.azentio.screening.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ScreeningProperties.class)
public class AppConfig {
}
