package com.example.traintimeapp.pages

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel

@Composable
fun Search(navController: NavController, viewModel: MyViewModel) {
    val routes by viewModel.routes.collectAsState()

    LazyColumn {
        items(routes) { route ->
            Text(route.longName)
        }
    }
}