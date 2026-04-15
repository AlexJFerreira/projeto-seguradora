package br.com.alex.project.infrastructure.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "br.com.alex.project.infrastructure.client")
public class FeignConfig {}
