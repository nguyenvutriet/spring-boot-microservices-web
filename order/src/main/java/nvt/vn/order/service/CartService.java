package nvt.vn.order.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nvt.vn.order.clients.ProductServiceClient;
import nvt.vn.order.clients.UserServiceClient;
import nvt.vn.order.dto.CartItemRequest;
import nvt.vn.order.dto.ProductResponse;
import nvt.vn.order.dto.UserResponse;
import nvt.vn.order.model.CartItem;
import nvt.vn.order.repository.CartItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;
    int attempt = 0;

//    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallback")
    @Retry(name = "productService", fallbackMethod = "addToCartFallback")
    public boolean addToCart(String userId, CartItemRequest request) {
        System.out.println("Attempt number: " + (++attempt));
        ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId()+"");

        if(productResponse == null || productResponse.getStockQuantity() < request.getQuantity()){
            return false;
        }

        UserResponse userResponse = userServiceClient.getUserDetails(userId);
        if(userResponse == null){
            return false;
        }



        return true;
    }

    public boolean addToCartFallback(String userId, CartItemRequest request, Exception exception){

        System.out.println("Fallback method called due to: " + exception.getMessage());

        return false;
    }

    public boolean deleteItemFromCart(String userId, String productId) {
        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if(cartItem != null){
            cartItemRepository.delete(cartItem);
            return true;
        }

        return false;
    }

    public List<CartItem> getCart(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
