package com.devhari.gatewayservice.filter;

import com.devhari.gatewayservice.utils.JwtUtil;
import org.jspecify.annotations.NonNull;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private RouteValidator validator;
    private JwtUtil jwtUtil;

    public AuthenticationFilter(RouteValidator validator, JwtUtil jwtUtil) {
        super(Config.class);
        this.validator = validator;
        this.jwtUtil = jwtUtil;
    }

    /*public static HandlerFilterFunction<ServerResponse, ServerResponse> jwtAuth(){
        return ((request, next) -> {

            if(!validator.isSecured.test(new ServletServerHttpRequest(request.servletRequest()))) {
                String authHeader = request.headers().firstHeader(HttpHeaders.AUTHORIZATION);

                if(authHeader == null || !authHeader.startsWith("Bearer ")){
                    throw new RuntimeException("Authorization header missing");
                }

                String token = authHeader.substring(7);

                //restClient.get().uri("http://IDENTITY-SERVICE/auth/validate?token=" + token).retrieve().body(String.class);

                String subject = jwtUtil.validateToken(token);

                ServerRequest modifiedRequest = ServerRequest.from(request)
                        .header("X-Authenticated-User", subject)
                        .build();

                return next.handle(modifiedRequest);
            }
            return next.handle(request);
        });
    }*/

    @Override
    public String name() {
        return "JwtAuth";
    }

    @Override
    public GatewayFilter apply(@NonNull Config config) {
        return (exchange, chain) -> {
            // Reactive JWT validation using exchange.getRequest() / exchange.getResponse()
            ServerHttpRequest request = exchange.getRequest();
            if(!validator.isSecured.test(request)){
                String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    return onError(exchange);
                }

                String token = authHeader.substring(7);
                String subject;
                try {
                    subject = jwtUtil.validateToken(token);
                } catch (Exception ex) {
                    return Mono.error(ex);
                }
                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-Authenticated-User", subject)
                        .build();

                ServerWebExchange mutatedExchange = exchange.mutate()
                        .request(mutatedRequest)
                        .build();

                return chain.filter(mutatedExchange);
            }
            return chain.filter(exchange);
        };
    }


    private Mono<Void> onError(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    public static class Config {
    }
}
