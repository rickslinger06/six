package com.six_service_files.client;

import com.six_security_library.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class IdentityClient {

    private final WebClient webClient;
    private final JwtTokenProvider jwtTokenProvider;

    @Autowired
    public IdentityClient(WebClient.Builder webClientBuilder, JwtTokenProvider jwtTokenProvider) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public Mono<Long> getUserByUsername(String token) {
        try {

            String username = jwtTokenProvider.getUsernameFromToken(token);

            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/identity/user/{username}")
                            .build(username))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(Long.class)
                    .doOnError(WebClientResponseException.class, e -> {
                        System.err.println("Identity service error: " + e.getRawStatusCode());
                        System.err.println("Response: " + e.getResponseBodyAsString());
                    });

        } catch (Exception e) {
            e.printStackTrace();
            return Mono.error(new RuntimeException("Invalid token", e));
        }
    }
}
