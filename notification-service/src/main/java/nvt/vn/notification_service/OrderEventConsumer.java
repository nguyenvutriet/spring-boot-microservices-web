package nvt.vn.notification_service;

import nvt.vn.notification_service.payload.OrderCreatedEvent;
import nvt.vn.notification_service.payload.OrderStatus;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderEventConsumer {

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleOrderEvent(OrderCreatedEvent orderEvent){

        System.out.println("Received Order Event: " + orderEvent);

        Long orderId = Long.valueOf(orderEvent.getOrderId());
        OrderStatus status = orderEvent.getStatus();

        System.out.println("Order ID: " + orderId + ", Status: " + status);

        // update db
        // send notification
        // send emails
        // generate invoice
        // send seller notification

    }

}
