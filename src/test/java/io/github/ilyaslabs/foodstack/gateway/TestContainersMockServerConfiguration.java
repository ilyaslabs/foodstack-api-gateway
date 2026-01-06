package io.github.ilyaslabs.foodstack.gateway;

import org.mockserver.client.MockServerClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mockserver.MockServerContainer;
import org.testcontainers.utility.DockerImageName;

/**
 *
 * @author Muhammad Ilyas (m.ilyas@live.com)
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestContainersMockServerConfiguration {

    @Bean(initMethod = "start", destroyMethod = "stop")
    MockServerContainer mockServerContainer() {
        return new MockServerContainer(DockerImageName.parse("mockserver/mockserver:5.15.0"));
    }

    @Bean
    MockServerClient mockServerClient(MockServerContainer mockServerContainer) {
        return new MockServerClient(mockServerContainer.getHost(), mockServerContainer.getServerPort());
    }

    @Bean
    RouteLocator testRoutes(RouteLocatorBuilder builder, MockServerContainer mockServer) {
        String uri = "http://" + mockServer.getHost() + ":" + mockServer.getServerPort();
        return builder.routes()
                .route("test-service", r -> r.path("/test-service/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri(uri))
                .build();
    }
}
