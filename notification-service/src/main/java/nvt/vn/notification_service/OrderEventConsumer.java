package nvt.vn.notification_service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderEventConsumer {

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleOrderEvent(Map<String, Object> orderEvent){

        System.out.println("Received Order Event: " + orderEvent);

        Long orderId = Long.valueOf(orderEvent.get("orderId").toString());
        String status = orderEvent.get("status").toString();

        System.out.println("Order ID: " + orderId + ", Status: " + status);

        // update db
        // send notification
        // send emails
        // generate invoice
        // send seller notification




    }

}
