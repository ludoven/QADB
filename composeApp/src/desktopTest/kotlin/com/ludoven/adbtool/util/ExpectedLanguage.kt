package com.ludoven.adbtool.util

import java.util.Locale

internal fun l10n(zh: String, en: String): String =
    if (Locale.getDefault().language == "zh") zh else en
