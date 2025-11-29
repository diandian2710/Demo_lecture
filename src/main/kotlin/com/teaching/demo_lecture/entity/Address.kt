package com.teaching.demo_lecture.entity

import jakarta.persistence.*

@Entity
@Table(name = "address")
data class Address(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val street: String,
    val city: String,
    val state: String,
    @Column(name = "zip_code")
    val zipCode: String,
    val country: String
)