package com.ifochka.m14n.rest.chart.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "WEEK")
data class WeekEntity(
    @Id
    @Column(name = "WEEK_ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "DATE")
    var date: String? = null,
) {
    override fun toString() = date.toString()
}
