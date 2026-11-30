package com.example.traintimeapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class GtfsRepository(private val context: Context, private val db: AppDb) {
    private val dao = db.gtfsDao()

    val routes: Flow<List<TrainRoute>> = dao.getAllRoutes()
    val stops: Flow<List<Stop>> = dao.getAllStops()

    suspend fun loadDataIfNeeded() = GtfsLoader.loadIfNeeded(context, db)
    suspend fun stopTimeCount() = dao.stopTimeCount()
}