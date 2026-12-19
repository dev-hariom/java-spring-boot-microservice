package com.devhari.service;

import com.devhari.dto.OrderResponseDTO;
import com.devhari.dto.PaymentDTO;
import com.devhari.dto.UserDTO;
import com.devhari.entity.Order;
import com.devhari.repository.OrderRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.UUID;

@Service
public class OrderService {

    private static final String ORDERSERVICE = "orderService";

    @Autowired
    private OrderRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    //@Lazy
    private RestClient restClient;

    @Value("${order.producer.topic.name}")
    private String topicName;

    /*@Value("$(spring.application.name)")
    private String fetchPaymentServiceName;

    @Value("$(spring.application.name)")
    private String fetchUserServiceName;*/

    public String placeAnOrder(Order order) {
        //save a copy in order-service DB
        order.setPurchaseDate(new Date());
        order.setOrderId(UUID.randomUUID().toString().split("-")[0]);
        repository.save(order);
        //send it to payment service using kafka
        kafkaTemplate.send(topicName, new ObjectMapper().writeValueAsString(order));
        return "Your order with (" + order.getOrderId() + ") has been placed ! we will notify once it will confirm";
    }

    @CircuitBreaker(name = ORDERSERVICE, fallbackMethod = "getOrderDetails")
    public OrderResponseDTO getOrder(String orderId) {
        //own DB -> ORDER
        Order order = repository.findByOrderId(orderId);
        //PAYMENT-> REST call payment-service
        PaymentDTO paymentDTO = restClient.get().uri("http://PAYMENT-SERVICE/payments/" + orderId).retrieve().body(PaymentDTO.class);
        //user-info-> rest call user-service
        UserDTO userDTO = restClient.get().uri("http://USER-SERVICE/users/" + order.getUserId()).retrieve().body(UserDTO.class);
        return OrderResponseDTO.builder().order(order).paymentResponse(paymentDTO).userInfo(userDTO).build();
    }

    public OrderResponseDTO getOrderDetails(Exception ex) {
        return OrderResponseDTO.builder()
                .message("fallback message")
                .build();
    }
}
