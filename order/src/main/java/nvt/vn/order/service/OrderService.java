package nvt.vn.order.service;

import lombok.RequiredArgsConstructor;
import nvt.vn.order.dto.OrderResponse;
import nvt.vn.order.model.CartItem;
import nvt.vn.order.model.Order;
import nvt.vn.order.model.OrderItem;
import nvt.vn.order.model.OrderStatus;
import nvt.vn.order.repository.OrderRepository;
import org.modelmapper.ModelMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
    private final RabbitTemplate rabbitTemplate;


    public Optional<OrderResponse> createOrder(Long userId) {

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

        rabbitTemplate.convertAndSend(exchangeName, routingKey,
                Map.of("orderId", savedOrder.getId(), "status", "CREATED"));

        return Optional.of(modelMapper.map(savedOrder, OrderResponse.class));
    }


}
