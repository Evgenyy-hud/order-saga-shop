package com.example;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.URI;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;


@Component
public class ReverseProxy {

    private static final Logger log = LoggerFactory.getLogger(ReverseProxy.class);

    private static final Set<String> SKIP = Set.of(
            "host", "content-length", "connection", "transfer-encoding", "keep-alive", "expect");

    private final RestClient restClient;

    public ReverseProxy(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public ResponseEntity<byte[]> forward(String baseUrl, String prefix, HttpServletRequest request, byte[] body) {
        String path = request.getRequestURI();
        String stripped = path.startsWith(prefix) ? path.substring(prefix.length()) : path;
        if (stripped.isEmpty()) {
            stripped = "/";
        }
        String query = request.getQueryString();
        String target = baseUrl + stripped + (query == null ? "" : "?" + query);
        log.info("Шлюз: {} {} -> {}", request.getMethod(), path, target);

        byte[] payload = body == null ? new byte[0] : body;
        RestClient.RequestBodySpec spec = restClient
                .method(HttpMethod.valueOf(request.getMethod()))
                .uri(URI.create(target))
                .headers(headers -> copyRequestHeaders(request, headers));
        if (payload.length > 0) {
            spec = spec.body(payload);
        }
        return spec.exchange((clientRequest, clientResponse) -> toResponse(clientResponse));
    }

    private void copyRequestHeaders(HttpServletRequest request, HttpHeaders headers) {
        Enumeration<String> names = request.getHeaderNames();
        while (names != null && names.hasMoreElements()) {
            String name = names.nextElement();
            if (SKIP.contains(name.toLowerCase(Locale.ROOT))) {
                continue;
            }
            headers.addAll(name, Collections.list(request.getHeaders(name)));
        }
    }

    private ResponseEntity<byte[]> toResponse(ClientHttpResponse response) throws IOException {
        byte[] bytes = response.getBody().readAllBytes();
        HttpHeaders headers = new HttpHeaders();
        response.getHeaders().forEach((name, values) -> {
            if (!SKIP.contains(name.toLowerCase(Locale.ROOT))) {
                headers.addAll(name, values);
            }
        });
        headers.set("X-Gateway", "demo");
        return ResponseEntity.status(response.getStatusCode()).headers(headers).body(bytes);
    }
}
