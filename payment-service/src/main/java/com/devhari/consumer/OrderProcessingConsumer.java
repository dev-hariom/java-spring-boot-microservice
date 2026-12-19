package com.devhari.consumer;


import com.devhari.dto.Order;
import com.devhari.dto.User;
import com.devhari.entity.Payment;
import com.devhari.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;


import java.util.Date;

@Component
public class OrderProcessingConsumer {


    @Autowired
    private RestClient restClient;

    @Autowired
    private PaymentRepository repository;

    @KafkaListener(topics = "ORDER_PAYMENT_TOPIC")
    public void processOrder(String orderJsonString) {

        Order order = new ObjectMapper()
                .readValue(orderJsonString, Order.class);
        //build payment request
        Payment payment = Payment.builder()
                .payMode(order.getPaymentMode())
                .amount(order.getPrice())
                .paidDate(new Date())
                .userId(order.getUserId())
                .orderId(order.getOrderId())
                .build();
        if (payment.getPayMode().equals("COD")) {
            payment.setPaymentStatus("PENDING");
            //do rest call to user service (validate available amount) -> not required
        } else {
            //validation
            User user = restClient.get().uri("http://USER-SERVICE/users/" + payment.getUserId()).retrieve().body(User.class);
            if (payment.getAmount() > user.getAvailableAmount()) {
                throw new RuntimeException("Insufficient amount !");
            } else {
                payment.setPaymentStatus("PAID");
                restClient.put().uri("http://USER-SERVICE/users/"+payment.getUserId()+"/"+payment.getAmount()).retrieve().toBodilessEntity();
               // restTemplate.put(USER_SERVICE_URL + "/" + payment.getUserId() + "/" + payment.getAmount(), null);
            }

        }
        repository.save(payment);

    }
}
