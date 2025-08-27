package by.baraznov.paymentservice.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Value("${random.number.api.url}")
    private String randomNumberUrl;

    @Bean
    public WebClient userClient() {
        return WebClient.builder()
                .baseUrl(randomNumberUrl)
                .build();
    }

}