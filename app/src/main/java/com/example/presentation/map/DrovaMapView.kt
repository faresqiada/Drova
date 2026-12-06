package com.example.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property.LINE_CAP_ROUND
import org.maplibre.android.style.layers.Property.LINE_JOIN_ROUND
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.sources.GeoJsonSource

/**
 * The app's map: MapLibre Native on the free OpenFreeMap vector tiles.
 * No API key, no billing account, no Google Maps.
 */
object DrovaMapConfig {
    const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
    const val ROUTE_SOURCE_ID = "drova-route"
    const val ROUTE_LAYER_ID = "drova-route-line"
    const val ROUTE_COLOR = "#1E9078"
}

/** Builds a GeoJSON LineString from the route points. */
fun routeGeoJson(points: List<LatLng>): String {
    val coords = points.joinToString(",") { "[${it.longitude},${it.latitude}]" }
    return """{"type":"Feature","geometry":{"type":"LineString","coordinates":[$coords]},"properties":{}}"""
}

/** MapLibre map with an optional destination marker and delivery route. */
@Composable
fun DrovaMapView(
    modifier: Modifier = Modifier,
    center: LatLng = LatLng(29.9695, 30.9443),
    zoom: Double = 13.5,
    destination: LatLng? = null,
    route: List<LatLng> = emptyList()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onStart()
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = { view ->
            view.getMapAsync { map ->
                map.cameraPosition = CameraPosition.Builder()
                    .target(center)
                    .zoom(zoom)
                    .build()
                map.setStyle(DrovaMapConfig.STYLE_URL) { style ->
                    destination?.let { map.addMarker(MarkerOptions().position(it)) }
                    if (route.size > 1) {
                        style.addSource(GeoJsonSource(DrovaMapConfig.ROUTE_SOURCE_ID, routeGeoJson(route)))
                        style.addLayer(
                            LineLayer(DrovaMapConfig.ROUTE_LAYER_ID, DrovaMapConfig.ROUTE_SOURCE_ID).withProperties(
                                lineColor(DrovaMapConfig.ROUTE_COLOR),
                                lineWidth(6f),
                                lineCap(LINE_CAP_ROUND),
                                lineJoin(LINE_JOIN_ROUND)
                            )
                        )
                    }
                }
            }
        }
    )
}
