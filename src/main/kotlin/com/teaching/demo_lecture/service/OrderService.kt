package com.teaching.demo_lecture.service

import com.teaching.demo_lecture.entity.Order
import com.teaching.demo_lecture.repository.OrderRepository
import org.springframework.stereotype.Service
import java.util.Optional

@Service
class OrderService(private val orderRepository: OrderRepository) {

    fun createOrder(order: Order): Order {
        return orderRepository.save(order)
    }

    fun getOrderById(id: Long): Optional<Order> {
        return orderRepository.findById(id)
    }

    fun getAllOrders(): List<Order> {
        return orderRepository.findAll()
    }

    fun updateOrder(id: Long, updatedOrder: Order): Order {
        return if (orderRepository.existsById(id)) {
            orderRepository.save(updatedOrder)
        } else {
            throw RuntimeException("Order with id $id not found")
        }
    }

    fun deleteOrder(id: Long) {
        orderRepository.deleteById(id)
    }
}