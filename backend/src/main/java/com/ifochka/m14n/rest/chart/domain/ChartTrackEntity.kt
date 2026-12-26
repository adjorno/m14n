package com.ifochka.m14n.rest.chart.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "CHART_TRACK")
data class ChartTrackEntity(
    @Id
    @Column(name = "_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @OneToOne
    @JoinColumn(name = "TRACK_ID")
    var track: TrackEntity? = null,
    @OneToOne
    @JoinColumn(name = "CHART_LIST_ID")
    var chartList: ChartListEntity? = null,
    @Column(name = "_RANK")
    var rank: Int = 0,
    @Column(name = "LAST_WEEK_RANK")
    var lastWeekRank: Int = 0,
) {
    override fun toString() = "$chartList - $rank. $track"
}
