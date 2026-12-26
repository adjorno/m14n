package com.ifochka.m14n.rest.chart.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "CHART_LIST")
data class ChartListEntity(
    @Id
    @Column(name = "_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @OneToOne
    @JoinColumn(name = "CHART_ID")
    var chart: ChartEntity? = null,
    @OneToOne
    @JoinColumn(name = "WEEK_ID")
    var week: WeekEntity? = null,
    @Column(name = "NUMBER")
    var number: Int? = null,
    @Column(name = "PREVIOUS_CHART_LIST_ID")
    var previousChartListId: Long? = null,
) {
    override fun toString() = "$number. $chart $week"
}
