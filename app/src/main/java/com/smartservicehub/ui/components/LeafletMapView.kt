package com.smartservicehub.ui.components

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun LeafletTrackingView(driverLat: Double, driverLng: Double, customerLat: Double, customerLng: Double, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.databaseEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.setSupportZoom(false)
                webViewClient = WebViewClient()
                
                val html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.7.1/dist/leaflet.css" />
                        <script src="https://unpkg.com/leaflet@1.7.1/dist/leaflet.js"></script>
                        <style>
                            #map { height: 100vh; width: 100%; background: #161922; }
                            body { margin: 0; padding: 0; background: #161922; }
                            .driver-icon { font-size: 24px; filter: drop-shadow(0 0 5px rgba(0,0,0,0.5)); }
                            .leaflet-container { background: #161922 !important; }
                        </style>
                    </head>
                    <body>
                        <div id="map"></div>
                        <script>
                            var map = L.map('map', {zoomControl: false}).setView([${"$"}{driverLat}, ${"$"}{driverLng}], 14);
                            
                            L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
                                attribution: '&copy; OpenStreetMap'
                            }).addTo(map);

                            var customerIcon = L.divIcon({
                                html: '<span style="font-size: 24px;">📍</span>',
                                className: 'customer-marker',
                                iconAnchor: [12, 24],
                                iconSize: [30, 30]
                            });

                            var driverIcon = L.divIcon({
                                html: '<span style="font-size: 24px;">🚗</span>',
                                className: 'driver-marker',
                                iconAnchor: [15, 15],
                                iconSize: [30, 30]
                            });

                            L.marker([${"$"}{customerLat}, ${"$"}{customerLng}], {icon: customerIcon}).addTo(map).bindPopup('Destination');
                            var driverMarker = L.marker([${"$"}{driverLat}, ${"$"}{driverLng}], {icon: driverIcon}).addTo(map).bindPopup('Driver is here');

                            var latlngs = [
                                [${"$"}{driverLat}, ${"$"}{driverLng}],
                                [${"$"}{customerLat}, ${"$"}{customerLng}]
                            ];
                            var polyline = L.polyline(latlngs, {color: '#4D5BF0', weight: 3, dashArray: '10, 10'}).addTo(map);

                            function updateDriver(lat, lng) {
                                driverMarker.setLatLng([lat, lng]);
                                map.panTo([lat, lng]);
                            }
                        </script>
                    </body>
                    </html>
                """.trimIndent()
                loadDataWithBaseURL("https://www.openstreetmap.org", html, "text/html", "UTF-8", null)
            }
        }
    )
}
