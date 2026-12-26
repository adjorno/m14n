package com.ifochka.m14n.rest.notification.telegram

interface PublicChannel {
    fun post(text: String)
}
