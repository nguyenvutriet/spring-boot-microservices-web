package nvt.vn.order.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import nvt.vn.order.dto.CartItemRequest;
import nvt.vn.order.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(
            @RequestHeader("X-User-ID") String userId,
            @RequestBody CartItemRequest request
            ){
        if(!cartService.addToCart(userId, request)){
            return ResponseEntity.badRequest().body("Not able to complete request. Either product is out of stock or user does not exist");
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<String> removeFromCart(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String productId
    ){
        if(!cartService.deleteItemFromCart(userId, productId)){
            return ResponseEntity.badRequest().body("Failed to remove item from cart");
        }
        return ResponseEntity.ok().build();
    }

}
