package nvt.vn.notification_service;

import lombok.extern.slf4j.Slf4j;
import nvt.vn.notification_service.payload.OrderCreatedEvent;
import nvt.vn.notification_service.payload.OrderStatus;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Consumer;

@Service
@Slf4j
public class OrderEventConsumer {

//    @RabbitListener(queues = "${rabbitmq.queue.name}")
//    public void handleOrderEvent(OrderCreatedEvent orderEvent){
//
//        System.out.println("Received Order Event: " + orderEvent);
//
//        Long orderId = Long.valueOf(orderEvent.getOrderId());
//        OrderStatus status = orderEvent.getStatus();
//
//        System.out.println("Order ID: " + orderId + ", Status: " + status);
//
//        // update db
//        // send notification
//        // send emails
//        // generate invoice
//        // send seller notification
//
//    }

    @Bean
    public Consumer<OrderCreatedEvent> orderCreated(){
        return event -> {
            log.info("Received order created event for order: {}", event.getOrderId());
            log.info("Received order created event for usser id: {}", event.getUserId());


        };
    }


}
