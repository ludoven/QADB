package com.ludoven.adbtool.util

import java.util.Locale
import java.util.Properties

/** Synchronous desktop messages, also used outside Compose by ADB and the view models. */
internal object DesktopMessages {
    private val placeholder = Regex("""\{(\d+)}""")
    private val zh by lazy { load("zh") }
    private val en by lazy { load("en") }

    private fun load(code: String): Properties {
        val path = "/i18n/messages_$code.properties"
        val stream = checkNotNull(javaClass.getResourceAsStream(path)) { "Missing $path" }
        return stream.bufferedReader(Charsets.UTF_8).use { reader -> Properties().apply { load(reader) } }
    }

    fun text(locale: Locale, key: String, vararg args: Any?): String {
        val catalog = if (locale.language == "zh") zh else en
        val template = catalog.getProperty(key) ?: en.getProperty(key) ?: return key
        if (args.isEmpty()) return template
        return placeholder.replace(template) { match -> args[match.groupValues[1].toInt()].toString() }
    }
}

internal fun tr(key: String, vararg args: Any?): String =
    DesktopMessages.text(Locale.getDefault(), key, *args)
