package com.example.cineversecompose.feature.person.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.example.cineversecompose.core.model.PersonCredit
import com.example.cineversecompose.core.ui.transition.sharedComposable
import com.example.cineversecompose.feature.person.PersonScreen
import kotlinx.serialization.Serializable

@Serializable
data class PersonRoute(
    val id: Int,
    val name: String,
    val profilePath: String? = null,
)

fun NavController.navigateToPerson(id: Int, name: String, profilePath: String?) =
    navigate(PersonRoute(id = id, name = name, profilePath = profilePath))

fun NavGraphBuilder.personScreen(
    onBack: () -> Unit,
    onCreditClick: (PersonCredit) -> Unit,
) {
    sharedComposable<PersonRoute> {
        PersonScreen(onBack = onBack, onCreditClick = onCreditClick)
    }
}
