package com.app.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.app.ecommerce.dto.OrderItemDTO;
import com.app.ecommerce.dto.OrderResponse;
import com.app.ecommerce.model.CartItem;
import com.app.ecommerce.model.Order;
import com.app.ecommerce.model.OrderItem;
import com.app.ecommerce.model.OrderStatus;
import com.app.ecommerce.model.User;
import com.app.ecommerce.repository.OrderRepository;
import com.app.ecommerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
	
	private final CartService cartService;
	private final UserRepository userRepository;
	private final OrderRepository orderRepository;

	public Optional<OrderResponse> createOrder(String userId) {
		
		//Validate for cart items
		
		List<CartItem> cartItems=cartService.getAllCartItems(userId);
		if(cartItems.isEmpty()) {
			return Optional.empty();
		}
		
		// Validate for user
		
		Optional<User> userOpt=userRepository.findById(Long.valueOf(userId));
		if(userOpt.isEmpty()) {
			return Optional.empty();
		}
		
		User user=userOpt.get();
		
		//Calculate total price
		
		BigDecimal totalPrice = cartItems.stream()
				.map(CartItem::getPrice)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		
		//Create order
		
		Order order=new Order();
		order.setUser(user);
		order.setStatus(OrderStatus.CONFIRMED);
		order.setTotalAmount(totalPrice);
		
		List<OrderItem> orderItems= cartItems.stream()
				.map(item->new OrderItem(
						null,
						item.getProduct(),
						item.getQuantity(),
						item.getPrice(),
						order
					))
					.toList();
		
		order.setItems(orderItems);
		Order savedOrder=orderRepository.save(order);
		
		//Clear the cart
		
		cartService.clearCart(userId);		
		
		return Optional.of(mapToOrderResponse(savedOrder));
	}

	private OrderResponse mapToOrderResponse(Order order) {
		
		return new OrderResponse(
				order.getId(),
				order.getTotalAmount(),
				order.getStatus(),
				order.getItems().stream()
					.map(orderItem-> new OrderItemDTO(
						orderItem.getId(),
						orderItem.getProduct().getId(),
						orderItem.getQuantity(),
						orderItem.getPrice(),
						orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
					))
					.toList(),
			   order.getCreatedAt()
		);
	}

}
