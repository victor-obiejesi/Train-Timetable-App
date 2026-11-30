package com.example.traintimeapp.pages

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel

import com.example.traintimeapp.components.NoJourneySelected
@Composable
fun Map(navController: NavController, viewModel: MyViewModel, originId: String?, destId: String?) {
    if (originId == null || destId == null) {
        NoJourneySelected()
    } else {
        // TODO: show map from originId to destId
    }
}