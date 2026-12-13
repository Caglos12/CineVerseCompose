package com.example.cineversecompose.core.network.locale

import java.util.Locale
import javax.inject.Inject

interface LocaleProvider {
    fun language(): String

    fun languageTag(): String

    fun region(): String
}

internal class DeviceLocaleProvider @Inject constructor() : LocaleProvider {

    override fun language(): String = Locale.getDefault().language.ifBlank { DEFAULT_LANGUAGE }

    override fun languageTag(): String {
        val country = Locale.getDefault().country
        return if (country.length == 2) "${language()}-$country" else language()
    }

    override fun region(): String =
        Locale.getDefault().country.takeIf { it.length == 2 } ?: DEFAULT_REGION

    private companion object {
        const val DEFAULT_LANGUAGE = "es"
        const val DEFAULT_REGION = "MX"
    }
}
