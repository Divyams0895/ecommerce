package com.app.ecommerce.service;

import com.app.ecommerce.dto.CartItemRequest;
import com.app.ecommerce.model.CartItem;
import com.app.ecommerce.model.Product;
import com.app.ecommerce.model.User;
import com.app.ecommerce.repository.CartItemRepository;
import com.app.ecommerce.repository.ProductRepository;
import com.app.ecommerce.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    public boolean addToCart(String userId, CartItemRequest request) {
        //Look for product
        Optional<Product> productOpt=productRepository.findById(request.getProductId());
        if(productOpt.isEmpty())
            return false;

        // Checking for stock
        Product product=productOpt.get();
        if(product.getStockQuantity()<request.getQuantity())
            return false;

        // Checking for user
        Optional<User> userOpt=userRepository.findById(Long.valueOf(userId));
        if(userOpt.isEmpty())
            return false;

        User user=userOpt.get();

        CartItem existingcartItem = cartItemRepository.findByUserAndProduct(user,product);
        if(existingcartItem != null){
            // Update the quantity
            existingcartItem.setQuantity(existingcartItem.getQuantity()+ request.getQuantity());
            existingcartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingcartItem.getQuantity())));
            cartItemRepository.save(existingcartItem);
        }else{
            // Create new cart item
            CartItem cartItem=new CartItem();
            cartItem.setProduct(product);
            cartItem.setUser(user);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemRepository.save(cartItem);
        }
        return true;
    }

    public boolean deleteItemFromCart(String userId, Long productId) {
        Optional<Product> productOpt=productRepository.findById(productId);
        Optional<User> userOpt=userRepository.findById(Long.valueOf(userId));

        if(productOpt.isPresent() && userOpt.isPresent()){
            cartItemRepository.deleteByUserAndProduct(userOpt.get(),productOpt.get());
            return true;
        }
    return false;

    }

    public List<CartItem> getAllCartItems(String userId) {
    	return userRepository.findById(Long.valueOf(userId))
    			.map(cartItemRepository::findByUser)
    			.orElseGet(List::of);

    }

	public void clearCart(String userId) {
		userRepository.findById(Long.valueOf(userId)).ifPresent(
		cartItemRepository::deleteByUser
	);
		
	}
}
