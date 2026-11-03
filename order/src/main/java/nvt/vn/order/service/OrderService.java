package nvt.vn.order.service;

import nvt.vn.order.dto.OrderResponse;
import nvt.vn.order.model.CartItem;
import nvt.vn.order.model.Order;
import nvt.vn.order.model.OrderItem;
import nvt.vn.order.model.OrderStatus;
import nvt.vn.order.repository.OrderRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;


    @Autowired
    private ModelMapper modelMapper;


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

        return Optional.of(modelMapper.map(savedOrder, OrderResponse.class));
    }


}
