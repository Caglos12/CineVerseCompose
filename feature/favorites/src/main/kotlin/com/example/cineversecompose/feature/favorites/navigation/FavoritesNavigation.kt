package com.example.cineversecompose.feature.favorites.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.transition.sharedComposable
import com.example.cineversecompose.feature.favorites.FavoritesScreen
import com.example.cineversecompose.feature.favorites.detail.FavoriteDetailScreen
import kotlinx.serialization.Serializable

@Serializable
data object FavoritesRoute

@Serializable
data class FavoriteDetailRoute(
    val id: Int,
    val isTvShow: Boolean,
    val title: String,
    val posterPath: String? = null,
)

fun NavController.navigateToFavorites(navOptions: NavOptions? = null) = navigate(FavoritesRoute, navOptions)

fun NavController.navigateToFavoriteDetail(favorite: FavoriteMedia) = navigate(
    FavoriteDetailRoute(
        id = favorite.id,
        isTvShow = favorite.type == MediaType.TV,
        title = favorite.title,
        posterPath = favorite.posterPath,
    ),
)

fun NavGraphBuilder.favoritesScreen(onFavoriteClick: (FavoriteMedia) -> Unit) {
    sharedComposable<FavoritesRoute> {
        FavoritesScreen(onFavoriteClick = onFavoriteClick)
    }
}

fun NavGraphBuilder.favoriteDetailScreen(onBack: () -> Unit) {
    sharedComposable<FavoriteDetailRoute> {
        FavoriteDetailScreen(onBack = onBack)
    }
}
