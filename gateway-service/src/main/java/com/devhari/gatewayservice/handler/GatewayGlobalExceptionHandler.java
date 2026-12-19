package com.devhari.gatewayservice.handler;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@Order(-2) // it runs before Spring Boot's default error handler (-1)
public class GatewayGlobalExceptionHandler implements WebExceptionHandler {

    /*@ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<String> handleJwtExpiredException(ExpiredJwtException expiredJwtException) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\": \"Token is expired. Please generate new token. \"}");

    }*/

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if(exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }
        String body;
        if(ex instanceof ExpiredJwtException){
            body = "{\"message\": \"Token is expired. Please generate new token. \"}";
        }else if(ex instanceof JwtException){
            body = "{\"message\": \"Invalid token.\"}";
        }else{
            return Mono.error(ex);
        }

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
