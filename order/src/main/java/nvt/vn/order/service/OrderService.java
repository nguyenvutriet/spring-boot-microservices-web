package nvt.vn.order.service;

import lombok.RequiredArgsConstructor;
import nvt.vn.order.dto.OrderItemDTO;
import nvt.vn.order.dto.OrderResponse;
import nvt.vn.order.dtos.OrderCreatedEvent;
import nvt.vn.order.model.CartItem;
import nvt.vn.order.model.Order;
import nvt.vn.order.model.OrderItem;
import nvt.vn.order.model.OrderStatus;
import nvt.vn.order.repository.OrderRepository;
import org.modelmapper.ModelMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ModelMapper modelMapper;
//    private final RabbitTemplate rabbitTemplate;
    private final StreamBridge streamBridge;



    public Optional<OrderResponse> createOrder(String userId) {

        List<CartItem> cartItems = cartService.getCart(userId);
        if(cartItems.isEmpty()){
            return Optional.empty();
        }



        BigDecimal totalPrice = cartItems.stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(totalPrice);

        List<OrderItem> orderItems = cartItems.stream()
                .map(items -> new OrderItem(
                        null,
                        items.getProductId(),
                        items.getQuantity(),
                        items.getPrice(),
                        order
                ))
                .collect(Collectors.toList());
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userId);

        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getStatus(),
                mapToOrderItemDTOs(savedOrder.getItems()),
                savedOrder.getTotalAmount(),
                savedOrder.getCreatedAt()

        );

//        rabbitTemplate.convertAndSend(exchangeName, routingKey,
//                Map.of("orderId", savedOrder.getId(), "status", "CREATED"));

        streamBridge.send("createOrder-out-0", event);
        return Optional.of(modelMapper.map(savedOrder, OrderResponse.class));
    }

    private List<OrderItemDTO> mapToOrderItemDTOs(List<OrderItem> items){
        return items.stream()
                .map(item -> new OrderItemDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(new BigDecimal(item.getQuantity()))
                )).collect(Collectors.toList());
    }


}
