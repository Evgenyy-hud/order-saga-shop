package com.example;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class GatewayController {

    private final ReverseProxy proxy;
    private final String orderUrl;

    public GatewayController(ReverseProxy proxy, @Value("${order.url}") String orderUrl) {
        this.proxy = proxy;
        this.orderUrl = orderUrl;
    }

    @RequestMapping("/orders/**")
    public ResponseEntity<byte[]> orders(HttpServletRequest request,
                                         @RequestBody(required = false) byte[] body) {
        return proxy.forward(orderUrl, "/orders", request, body);
    }
}