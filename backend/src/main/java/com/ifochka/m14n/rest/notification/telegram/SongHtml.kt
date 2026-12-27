package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.springframework.web.util.HtmlUtils
import java.net.URLEncoder

fun TrackEntity.toHtml() = "<b>${HtmlUtils.htmlEscape("${artist?.name ?: artistName} – $title", "UTF-8")}</b>"

fun TrackEntity.youTubeSearch() =
    "https://www.youtube.com/results?search_query=" + URLEncoder.encode(toString(), Charsets.UTF_8)
