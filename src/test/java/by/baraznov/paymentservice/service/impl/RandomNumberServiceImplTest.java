package by.baraznov.paymentservice.service.impl;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

public class RandomNumberServiceImplTest {

    @Test
    void shouldReturnRandomNumber() {
        ExchangeFunction exchangeFunction = Mockito.mock(ExchangeFunction.class);
        ClientResponse response = ClientResponse.create(org.springframework.http.HttpStatus.OK)
                .body("42")
                .build();
        Mockito.when(exchangeFunction.exchange(Mockito.any()))
                .thenReturn(Mono.just(response));
        WebClient webClient = WebClient.builder().exchangeFunction(exchangeFunction).build();
        RandomNumberServiceImpl service = new RandomNumberServiceImpl(webClient);

        Integer result = service.getRandomNumber();

        assertThat(result).isEqualTo(42);
    }
}
