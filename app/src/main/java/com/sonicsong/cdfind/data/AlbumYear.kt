package com.sonicsong.cdfind.data

fun releaseYear(year: String): Int? =
    year.take(4).toIntOrNull()?.takeIf { it >= 1000 }

fun releaseDecade(year: String): Int? =
    releaseYear(year)?.let { it / 10 * 10 }
