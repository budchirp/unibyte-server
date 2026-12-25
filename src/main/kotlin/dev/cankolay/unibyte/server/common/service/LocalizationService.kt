package dev.cankolay.unibyte.server.common.service

import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Service
import java.util.*

@Service
class LocalizationService(private val messageSource: MessageSource) {
    fun get(key: String, locale: Locale = LocaleContextHolder.getLocale()): String = try {
        messageSource.getMessage(key, null, locale)
    } catch (_: Exception) {
        key
    }

    fun get(key: String, args: Array<out Any>, locale: Locale = LocaleContextHolder.getLocale()): String = try {
        messageSource.getMessage(key, args, locale)
    } catch (_: Exception) {
        key
    }

    fun getNullable(key: String, locale: Locale = LocaleContextHolder.getLocale()): String? = try {
        messageSource.getMessage(key, null, locale)
    } catch (_: Exception) {
        null
    }
}
