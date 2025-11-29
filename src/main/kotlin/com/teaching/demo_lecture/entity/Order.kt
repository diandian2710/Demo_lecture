package com.teaching.demo_lecture.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "orders")
data class Order(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @Column(name = "customer_name")
    val customerName: String,
    @Column(name = "order_date")
    val orderDate: LocalDateTime,
    @Column(name = "total_amount")
    val totalAmount: BigDecimal,
    val status: String,

    @OneToOne(cascade = [CascadeType.ALL])
    @JoinColumn(name = "shipping_address_id", referencedColumnName = "id")
    val shippingAddress: Address
)
