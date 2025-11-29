package com.teaching.demo_lecture.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.teaching.demo_lecture.entity.Address
import com.teaching.demo_lecture.entity.Order
import com.teaching.demo_lecture.repository.OrderRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.math.BigDecimal
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var orderRepository: OrderRepository

    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        orderRepository.deleteAll()
        objectMapper = ObjectMapper()
        objectMapper.registerModule(JavaTimeModule())
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    }

    @Test
    fun testCreateOrder() {
        val address =
            Address(street = "123 Test St", city = "Test City", state = "TS", zipCode = "00000", country = "Testland")
        val order = Order(
            customerName = "Test Customer",
            orderDate = LocalDateTime.now(),
            totalAmount = BigDecimal("99.99"),
            status = "PENDING",
            shippingAddress = address
        )

        mockMvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").isNumber)
            .andExpect(jsonPath("$.customerName").value(order.customerName))
            .andExpect(jsonPath("$.shippingAddress.street").value(address.street))

        // Verify that the order is actually saved in the database
        assert(orderRepository.count() == 1L)
    }

    @Test
    fun testGetOrderById() {
        val address =
            Address(street = "456 Get St", city = "Get City", state = "GT", zipCode = "11111", country = "Getland")
        val savedOrder = orderRepository.save(
            Order(
                customerName = "Get Customer",
                orderDate = LocalDateTime.now(),
                totalAmount = BigDecimal("123.45"),
                status = "SHIPPED",
                shippingAddress = address
            )
        )

        mockMvc.perform(get("/orders/{id}", savedOrder.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(savedOrder.id))
            .andExpect(jsonPath("$.customerName").value(savedOrder.customerName))
            .andExpect(jsonPath("$.shippingAddress.street").value(address.street))
    }

    @Test
    fun testGetOrderById_NotFound() {
        mockMvc.perform(get("/orders/{id}", 999L))
            .andExpect(status().isNotFound)
    }

    @Test
    fun testGetAllOrders() {
        val address1 =
            Address(street = "789 All St", city = "All City", state = "AL", zipCode = "22222", country = "Allland")
        val address2 =
            Address(street = "101 All St", city = "All City2", state = "AL", zipCode = "33333", country = "Allland")
        orderRepository.save(
            Order(
                customerName = "All Customer 1",
                orderDate = LocalDateTime.now(),
                totalAmount = BigDecimal("10.00"),
                status = "PENDING",
                shippingAddress = address1
            )
        )
        orderRepository.save(
            Order(
                customerName = "All Customer 2",
                orderDate = LocalDateTime.now(),
                totalAmount = BigDecimal("20.00"),
                status = "DELIVERED",
                shippingAddress = address2
            )
        )

        mockMvc.perform(get("/orders"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].customerName").exists())
            .andExpect(jsonPath("$[1].customerName").exists())
    }

    @Test
    fun testUpdateOrder() {
        val address =
            Address(street = "111 Update St", city = "Update City", state = "UP", zipCode = "44444", country = "Upland")
        val savedOrder = orderRepository.save(
            Order(
                customerName = "Update Customer",
                orderDate = LocalDateTime.now(),
                totalAmount = BigDecimal("50.00"),
                status = "PENDING",
                shippingAddress = address
            )
        )

        val updatedAddress = Address(
            id = savedOrder.shippingAddress.id,
            street = "222 New Update St",
            city = "New Update City",
            state = "NU",
            zipCode = "55555",
            country = "New Upland"
        )
        val updatedOrder =
            savedOrder.copy(customerName = "Updated Customer", status = "DELIVERED", shippingAddress = updatedAddress)

        mockMvc.perform(
            put("/orders/{id}", savedOrder.id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedOrder))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.customerName").value("Updated Customer"))
            .andExpect(jsonPath("$.status").value("DELIVERED"))
            .andExpect(jsonPath("$.shippingAddress.street").value(updatedAddress.street))
    }

    @Test
    fun testUpdateOrder_NotFound() {
        val address = Address(
            street = "333 No-Exist St",
            city = "No-Exist City",
            state = "NE",
            zipCode = "66666",
            country = "No-Existland"
        )
        val nonExistentOrder = Order(
            id = 999L,
            customerName = "Non Existent",
            orderDate = LocalDateTime.now(),
            totalAmount = BigDecimal("1.00"),
            status = "CANCELLED",
            shippingAddress = address
        )

        mockMvc.perform(
            put("/orders/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(nonExistentOrder))
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun testDeleteOrder() {
        val address = Address(
            street = "444 Delete St",
            city = "Delete City",
            state = "DE",
            zipCode = "77777",
            country = "Deleteland"
        )
        val savedOrder = orderRepository.save(
            Order(
                customerName = "Delete Customer",
                orderDate = LocalDateTime.now(),
                totalAmount = BigDecimal("75.00"),
                status = "PENDING",
                shippingAddress = address
            )
        )

        mockMvc.perform(delete("/orders/{id}", savedOrder.id))
            .andExpect(status().isNoContent)

        // Verify that the order is actually deleted from the database
        assert(orderRepository.findById(savedOrder.id).isEmpty)
    }
}