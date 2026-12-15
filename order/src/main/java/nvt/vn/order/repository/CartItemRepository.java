package nvt.vn.order.repository;

import nvt.vn.order.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    CartItem findByUserIdAndProductId(String userId, String productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserId(String userId);

    List<CartItem> findByUserId(String userId);
}
