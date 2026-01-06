package com.ghafour.marrakechguide.ui.screen.map

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    places: List<com.ghafour.marrakechguide.data.model.Place>,
    onPlaceClick: (String) -> Unit
) {
    val marrakech = LatLng(31.6295, -7.9811)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(marrakech, 13f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Map") }
            )
        }
    ) { padding ->
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            cameraPositionState = cameraPositionState
        ) {
            places.forEach { place ->
                Marker(
                    state = MarkerState(position = LatLng(place.lat, place.lng)),
                    title = place.name,
                    snippet = place.descriptionShort,
                    onClick = {
                        onPlaceClick(place.id)
                        true
                    }
                )
            }
        }
    }
}

