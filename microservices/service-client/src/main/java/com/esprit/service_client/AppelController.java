package com.esprit.service_client;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class AppelController {

    private final RestClient restClient;

    public AppelController(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://service-projets").build();
    }

    @GetMapping("/appel")
    public String appel() {
        return restClient.get().uri("/projets").retrieve().body(String.class);
    }
}
