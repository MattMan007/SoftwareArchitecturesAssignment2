package com.restaurant.util;

import com.restaurant.dto.OrderDTO;
import com.restaurant.dto.OrderItemDTO;
import com.restaurant.entity.Order;
import com.restaurant.entity.OrderItem;

import java.util.stream.Collectors;

/**
 * Mapper utility for converting between Entity and DTO
 */
public class OrderMapper {
    
    /**
     * Convert Order entity to OrderDTO
     */
    public static OrderDTO toDTO(Order order) {
        if (order == null) {
            return null;
        }
        
        return OrderDTO.builder()
            .id(order.getId())
            .customerName(order.getCustomerName())
            .customerEmail(order.getCustomerEmail())
            .customerPhone(order.getCustomerPhone())
            .status(order.getStatus())
            .totalAmount(order.getTotalAmount())
            .items(order.getItems().stream()
                .map(OrderMapper::toDTO)
                .collect(Collectors.toList()))
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .paymentMethod(order.getPaymentMethod())
            .deliveryAddress(order.getDeliveryAddress())
            .specialInstructions(order.getSpecialInstructions())
            .build();
    }
    
    /**
     * Convert OrderDTO to Order entity
     */
    public static Order toEntity(OrderDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Order order = Order.builder()
            .id(dto.getId())
            .customerName(dto.getCustomerName())
            .customerEmail(dto.getCustomerEmail())
            .customerPhone(dto.getCustomerPhone())
            .status(dto.getStatus())
            .totalAmount(dto.getTotalAmount())
            .paymentMethod(dto.getPaymentMethod())
            .deliveryAddress(dto.getDeliveryAddress())
            .specialInstructions(dto.getSpecialInstructions())
            .build();
        
        // Map items
        if (dto.getItems() != null) {
            dto.getItems().forEach(itemDTO -> {
                OrderItem item = toEntity(itemDTO);
                order.addItem(item);
            });
        }
        
        return order;
    }
    
    /**
     * Convert OrderItem entity to OrderItemDTO
     */
    public static OrderItemDTO toDTO(OrderItem item) {
        if (item == null) {
            return null;
        }
        
        return OrderItemDTO.builder()
            .id(item.getId())
            .itemName(item.getItemName())
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .notes(item.getNotes())
            .build();
    }
    
    /**
     * Convert OrderItemDTO to OrderItem entity
     */
    public static OrderItem toEntity(OrderItemDTO dto) {
        if (dto == null) {
            return null;
        }
        
        return OrderItem.builder()
            .id(dto.getId())
            .itemName(dto.getItemName())
            .quantity(dto.getQuantity())
            .price(dto.getPrice())
            .notes(dto.getNotes())
            .build();
    }
}

