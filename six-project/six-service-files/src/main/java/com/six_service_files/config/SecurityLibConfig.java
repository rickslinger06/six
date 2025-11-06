package com.six_service_files.config;

import com.six_security_library.config.SecurityIssuer;
import com.six_security_library.config.SecurityIssuersProperties;
import com.six_security_library.jwt.JwtTokenProvider;
import com.six_security_library.config.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, SecurityIssuersProperties.class})
public class SecurityLibConfig {
    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties jwtProperties,SecurityIssuersProperties  securityIssuersProperties) {
        return new JwtTokenProvider(jwtProperties, securityIssuersProperties);
    }
}
