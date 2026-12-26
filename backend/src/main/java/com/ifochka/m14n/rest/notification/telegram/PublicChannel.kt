package com.ifochka.m14n.rest.notification.telegram

import java.util.Locale

interface PublicChannel {
    fun post(write: (Locale) -> String)
}
