package com.example.traintimeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.traintimeapp.data.GtfsRepository
import com.example.traintimeapp.data.TrainRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyViewModel(private val repository: GtfsRepository) : ViewModel() {

    val routes: StateFlow<List<TrainRoute>> = repository.routes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

class MyViewModelFactory(private val repository: GtfsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyViewModel::class.java)) {
            return MyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}