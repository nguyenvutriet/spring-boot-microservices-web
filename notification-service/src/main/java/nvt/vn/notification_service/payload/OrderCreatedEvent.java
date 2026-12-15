package nvt.vn.notification_service.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {

    private Long orderId;
    private String userId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private List<OrderItemDTO> orderItems;
    private LocalDateTime createdAt;

    public OrderCreatedEvent(Long id, String userId, OrderStatus status, List<OrderItemDTO> orderItemDTOS, BigDecimal totalAmount, LocalDateTime createdAt) {
    }
}
