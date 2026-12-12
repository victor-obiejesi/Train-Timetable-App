package com.example.traintimeapp.pages

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import com.example.traintimeapp.components.NoJourneySelected
import com.example.traintimeapp.data.MapStop
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

@Composable
fun Map(navController: NavController, viewModel: MyViewModel, originId: String?, destId: String?) {
    if (originId == null || destId == null) {
        NoJourneySelected()
    } else {
        MapContent(viewModel, originId, destId)
    }
}

@Composable
private fun MapContent(viewModel: MyViewModel, originId: String, destId: String) {
    val stops by produceState<List<MapStop>?>(null, originId, destId) {
        value = viewModel.mapStops(originId, destId)
    }
    val list = stops

    when {
        list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        list.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No stops found for this journey")
        }
        else -> StopsMap(list)
    }
}

@Composable
private fun StopsMap(stops: List<MapStop>) {
    val context = LocalContext.current

    val mapView = remember {
        configureOsmdroid(context.applicationContext)
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    LaunchedEffect(stops) { drawJourney(mapView, stops) }

    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
}

private fun configureOsmdroid(context: Context) {
    val config = Configuration.getInstance()
    config.userAgentValue = "TrackTrack/1.0 (student project)"
    val base = File(context.cacheDir, "osmdroid")
    config.osmdroidBasePath = base
    config.osmdroidTileCache = File(base, "tiles")
}

private fun drawJourney(mapView: MapView, stops: List<MapStop>) {
    val points = stops.map { GeoPoint(it.lat, it.lon) }

    mapView.overlays.clear()
    mapView.overlays.add(Polyline().apply { setPoints(points) })
    stops.forEachIndexed { i, stop ->
        mapView.overlays.add(Marker(mapView).apply {
            position = points[i]
            title = stop.name
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        })
    }

    mapView.overlays.add(CopyrightOverlay(mapView.context))
    mapView.invalidate()

    val box = BoundingBox.fromGeoPoints(points)
    mapView.post { mapView.zoomToBoundingBox(box, false, 100) }
}