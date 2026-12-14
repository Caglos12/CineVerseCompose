package com.example.cineversecompose.core.ui.catalog

import androidx.annotation.StringRes
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.ui.R

@StringRes
fun MediaCategory.labelRes(): Int = when (this) {
    MediaCategory.MOVIE_POPULAR -> R.string.category_movie_popular
    MediaCategory.MOVIE_NOW_PLAYING -> R.string.category_movie_now_playing
    MediaCategory.MOVIE_UPCOMING -> R.string.category_movie_upcoming
    MediaCategory.MOVIE_TOP_RATED -> R.string.category_movie_top_rated
    MediaCategory.TV_POPULAR -> R.string.category_tv_popular
    MediaCategory.TV_AIRING_TODAY -> R.string.category_tv_airing_today
    MediaCategory.TV_ON_THE_AIR -> R.string.category_tv_on_the_air
    MediaCategory.TV_TOP_RATED -> R.string.category_tv_top_rated
}
