package org.predicta.spring.config;

import org.predicta.spring.key.SpringAccessKeyFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PredictaAutoConfiguration {

    @Bean
    public SpringAccessKeyFactory predictaKeyFactory() {
        return new SpringAccessKeyFactory();
    }
}
