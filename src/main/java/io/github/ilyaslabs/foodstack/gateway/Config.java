package io.github.ilyaslabs.foodstack.gateway;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @author Muhammad Ilyas (m.ilyas@live.com)
 */
@Configuration
@EnableConfigurationProperties({
        RsaKeyProperties.class,
        JwtConfig.class
})
class Config {
}
