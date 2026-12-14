package com.example.traintimeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.traintimeapp.data.GtfsRepository
import com.example.traintimeapp.data.Stop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import com.example.traintimeapp.data.TripLeg
import com.example.traintimeapp.data.StopOnTrip
import com.example.traintimeapp.data.NextDeparture
import com.example.traintimeapp.data.SavedJourney
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import com.example.traintimeapp.data.RecentSearch
import com.example.traintimeapp.data.MapStop
import com.example.traintimeapp.data.AppSettings

class MyViewModel(private val repository: GtfsRepository) : ViewModel() {

    private val _originQuery = MutableStateFlow("")
    val originQuery: StateFlow<String> = _originQuery

    private val _destQuery = MutableStateFlow("")
    val destQuery: StateFlow<String> = _destQuery

    private val _origin = MutableStateFlow<Stop?>(null)
    val origin: StateFlow<Stop?> = _origin

    private val _destination = MutableStateFlow<Stop?>(null)
    val destination: StateFlow<Stop?> = _destination

    fun onOriginQueryChange(text: String) {
        _originQuery.value = text
        _origin.value = null
    }

    fun onDestQueryChange(text: String) {
        _destQuery.value = text
        _destination.value = null
    }

    fun selectOrigin(stop: Stop) {
        _origin.value = stop
        _originQuery.value = stop.stopName
    }

    fun selectDestination(stop: Stop) {
        _destination.value = stop
        _destQuery.value = stop.stopName
    }

    val originMatches: StateFlow<List<Stop>> = matches(_originQuery)
    val destMatches: StateFlow<List<Stop>> = matches(_destQuery)

    private fun matches(query: StateFlow<String>): StateFlow<List<Stop>> =
        combine(repository.stops, query) { list, q ->
            if (q.isBlank()) list
            else list.filter { it.stopName.contains(q.trim(), ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun tripsFor(originId: String, destId: String, date: LocalDate): List<TripLeg> =
        repository.tripsFor(originId, destId, date)

    suspend fun stopsBetween(tripId: String, originId: String, destId: String): List<StopOnTrip> =
        repository.stopsBetween(tripId, originId, destId)

    suspend fun stopName(stopId: String): String? = repository.stopName(stopId)

    val saved: StateFlow<List<SavedJourney>> = repository.saved
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isSaved(originId: String, destId: String): Flow<Boolean> = repository.isSaved(originId, destId)

    fun toggleSaved(originId: String, destId: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            if (currentlySaved) repository.unsave(originId, destId)
            else repository.save(originId, destId)
        }
    }

    suspend fun nextDeparture(originId: String, destId: String, now: LocalDateTime): NextDeparture? =
        repository.nextDeparture(originId, destId, now)

    val recent: StateFlow<List<RecentSearch>> = repository.recent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun recordSearch(originId: String, destId: String) {
        viewModelScope.launch { repository.addRecent(originId, destId) }
    }

    suspend fun mapStops(originId: String, destId: String): List<MapStop> =
        repository.mapStops(originId, destId)

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setDarkMode(on: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(isDarkMode = on) } }
    }

    fun setEntriesPerPage(count: Int) {
        viewModelScope.launch { repository.updateSettings { it.copy(entriesPerPage = count) } }
    }

    fun setAccentColour(hex: String) {
        viewModelScope.launch { repository.updateSettings { it.copy(accentColour = hex) } }
    }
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