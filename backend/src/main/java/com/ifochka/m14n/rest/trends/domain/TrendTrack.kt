package com.ifochka.m14n.rest.trends.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.chart.domain.WeekEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "TREND_TRACK")
data class TrendTrack(
    @Id
    @Column(name = "_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @OneToOne
    @JoinColumn(name = "week_id")
    var week: WeekEntity? = null,
    @OneToOne
    @JoinColumn(name = "track_id")
    var track: TrackEntity? = null,
    @OneToOne
    @JoinColumn(name = "trend_type_id")
    var type: TrendType? = null,
)
