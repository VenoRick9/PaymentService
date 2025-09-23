package by.baraznov.paymentservice.service.impl;

import by.baraznov.paymentservice.service.RandomNumberService;
import by.baraznov.paymentservice.util.NumberServerException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@AllArgsConstructor
public class RandomNumberServiceImpl implements RandomNumberService {
    private final WebClient randomNumberClient;
    @Override
    public Integer getRandomNumber(){
        Mono<String> number = randomNumberClient
                .get()
                .uri("/integers/?num=1&min=1&max=100&col=1&base=10&format=plain&rnd=new")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(3))
                .onErrorResume(ex -> {
                    throw new NumberServerException("Random number service error: " + ex.getMessage());
                });
        String numberString = number.block();
        if (numberString == null) {
            throw new NumberServerException("Random number service returned null");
        }
        return Integer.valueOf(numberString.trim());
    }
}
