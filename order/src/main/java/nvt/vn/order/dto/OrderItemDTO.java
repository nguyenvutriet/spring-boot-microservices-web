package nvt.vn.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDTO {

    private Long id;
    private Long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subTotal;

    public OrderItemDTO(Long id, Long productId, Integer quantity, BigDecimal price, BigDecimal multiply) {
    }
}
