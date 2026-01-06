package io.github.ilyaslabs.foodstack.gateway;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 *
 * @author Muhammad Ilyas (m.ilyas@live.com)
 */
@Data
@ConfigurationProperties(prefix = "security.jwt")
class JwtConfig {

    private List<String> whitelist = List.of();
}
