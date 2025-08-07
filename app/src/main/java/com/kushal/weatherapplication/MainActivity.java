package com.kushal.weatherapplication;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.kushal.weatherapplication.model.CurrentWeather;
import com.kushal.weatherapplication.util.Constants;
import com.kushal.weatherapplication.viewmodel.WeatherViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = MainActivity.class.getSimpleName();
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final float DEFAULT_ZOOM = 15f;

    private GoogleMap mMap;
    private WeatherViewModel weatherViewModel;
    private boolean locationPermissionGranted = false;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Location lastKnownLocation;
    private Marker currentMarker;
    private FloatingActionButton fabForecast;
    private LatLng selectedLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate called");

        setContentView(R.layout.activity_main);

        // Initialize ViewModel
        weatherViewModel = new ViewModelProvider(this).get(WeatherViewModel.class);

        // Initialize the location provider
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize FAB for forecast
        fabForecast = findViewById(R.id.fab_forecast);
        fabForecast.setOnClickListener(v -> showForecast());
        fabForecast.setVisibility(View.GONE); // Hide initially

        // Check and request location permissions immediately
        getLocationPermission();

        // Initialize map fragment - this is critical
        initMap();
    }

    private void initMap() {
        Log.d(TAG, "initMap called");
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment == null) {
            Log.e(TAG, "Map fragment is null - check layout XML");
            Toast.makeText(this, "Error loading map. Please restart app.", Toast.LENGTH_LONG).show();
            return;
        }

        Log.d(TAG, "Getting map async");
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        Log.d(TAG, "onMapReady called");
        mMap = googleMap;

        // Configure map settings
        try {
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            mMap.getUiSettings().setZoomGesturesEnabled(true);
            mMap.getUiSettings().setScrollGesturesEnabled(true);
            mMap.getUiSettings().setRotateGesturesEnabled(true);

            // Set initial position to default
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(0, 0), 2));

            // Update location UI
            updateLocationUI();

            // Get device location and center map
            getDeviceLocation();

            // Set click listener for map
            mMap.setOnMapClickListener(latLng -> {
                Log.d(TAG, "Map clicked at: " + latLng.latitude + ", " + latLng.longitude);

                // Clear previous marker
                if (currentMarker != null) {
                    currentMarker.remove();
                }

                // Save selected location
                selectedLocation = latLng;

                // Show loading message
                Toast.makeText(MainActivity.this, "Loading weather data...", Toast.LENGTH_SHORT).show();

                // Get weather for clicked location
                weatherViewModel.getCurrentWeather(latLng.latitude, latLng.longitude)
                        .observe(this, weatherResponse -> {
                            if (weatherResponse != null) {
                                Log.d(TAG, "Weather data received for: " + weatherResponse.getName());
                                displayWeatherMarker(latLng, weatherResponse);
                                // Enable forecast button
                                fabForecast.setVisibility(View.VISIBLE);
                            } else {
                                Log.e(TAG, "Failed to get weather information");
                                Toast.makeText(MainActivity.this,
                                        "Failed to get weather information",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in onMapReady: " + e.getMessage(), e);
            Toast.makeText(this, "Map initialization error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void getLocationPermission() {
        Log.d(TAG, "getLocationPermission called");
        if (ContextCompat.checkSelfPermission(this.getApplicationContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationPermissionGranted = true;
            Log.d(TAG, "Location permission already granted");
            // If map is already initialized, update UI
            if (mMap != null) {
                updateLocationUI();
                getDeviceLocation();
            }
        } else {
            Log.d(TAG, "Requesting location permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        locationPermissionGranted = false;

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                locationPermissionGranted = true;
                Log.d(TAG, "Location permission granted");
            } else {
                Log.d(TAG, "Location permission denied");
            }
        }

        updateLocationUI();
        getDeviceLocation();
    }

    private void updateLocationUI() {
        Log.d(TAG, "updateLocationUI called");
        if (mMap == null) {
            Log.e(TAG, "Map is null in updateLocationUI");
            return;
        }

        try {
            if (locationPermissionGranted) {
                Log.d(TAG, "Enabling location features");
                mMap.setMyLocationEnabled(true);
                mMap.getUiSettings().setMyLocationButtonEnabled(true);
            } else {
                Log.d(TAG, "Location features disabled - no permission");
                mMap.setMyLocationEnabled(false);
                mMap.getUiSettings().setMyLocationButtonEnabled(false);
                lastKnownLocation = null;
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Error in updateLocationUI: " + e.getMessage(), e);
        }
    }

    private void getDeviceLocation() {
        Log.d(TAG, "getDeviceLocation called");
        try {
            if (locationPermissionGranted) {
                Log.d(TAG, "Getting last location");
                fusedLocationProviderClient.getLastLocation()
                        .addOnSuccessListener(this, location -> {
                            if (location != null) {
                                lastKnownLocation = location;
                                Log.d(TAG, "Got location: " + location.getLatitude() + ", " + location.getLongitude());

                                LatLng currentLocation = new LatLng(
                                        lastKnownLocation.getLatitude(),
                                        lastKnownLocation.getLongitude());

                                // Move camera to current location
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                        currentLocation, DEFAULT_ZOOM));

                                // Get and display weather for current location
                                selectedLocation = currentLocation;
                                weatherViewModel.getCurrentWeather(
                                                lastKnownLocation.getLatitude(),
                                                lastKnownLocation.getLongitude())
                                        .observe(this, weatherResponse -> {
                                            if (weatherResponse != null) {
                                                Log.d(TAG, "Weather data received for current location: " + weatherResponse.getName());
                                                displayWeatherMarker(currentLocation, weatherResponse);
                                                // Enable forecast button
                                                fabForecast.setVisibility(View.VISIBLE);
                                            } else {
                                                Log.e(TAG, "Failed to get weather for current location");
                                            }
                                        });
                            } else {
                                Log.d(TAG, "Current location is null, using defaults");
                                mMap.moveCamera(CameraUpdateFactory
                                        .newLatLngZoom(new LatLng(0, 0), 2));
                            }
                        })
                        .addOnFailureListener(this, e -> {
                            Log.e(TAG, "Error getting location", e);
                            mMap.moveCamera(CameraUpdateFactory
                                    .newLatLngZoom(new LatLng(0, 0), 2));
                        });
            } else {
                Log.d(TAG, "No location permission in getDeviceLocation");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Exception in getDeviceLocation: " + e.getMessage(), e);
        }
    }

    private void displayWeatherMarker(LatLng position, CurrentWeather weather) {
        Log.d(TAG, "Displaying weather marker");
        // Remove previous marker
        if (currentMarker != null) {
            currentMarker.remove();
        }

        // Format temperature and details
        String temp = String.format("%.1f°C", weather.getMain().getTemp() - 273.15);
        String title = weather.getName() + " - " + temp;
        String snippet = weather.getWeather().get(0).getDescription() +
                "\nHumidity: " + weather.getMain().getHumidity() + "%" +
                "\nWind: " + weather.getWind().getSpeed() + " m/s";

        // Add new marker
        MarkerOptions options = new MarkerOptions()
                .position(position)
                .title(title)
                .snippet(snippet);

        currentMarker = mMap.addMarker(options);
        if (currentMarker != null) {
            currentMarker.showInfoWindow();
        }
    }

    private void showForecast() {
        if (selectedLocation == null) {
            Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, WeatherForecastActivity.class);
        intent.putExtra("latitude", selectedLocation.latitude);
        intent.putExtra("longitude", selectedLocation.longitude);
        startActivity(intent);
    }

    // Custom info window adapter
    public class CustomInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {
        private final View infoWindow;

        CustomInfoWindowAdapter(MainActivity context) {
            infoWindow = context.getLayoutInflater().inflate(R.layout.info_window_layout, null);
        }

        @Override
        public View getInfoWindow(Marker marker) {
            render(marker, infoWindow);
            return infoWindow;
        }

        @Override
        public View getInfoContents(Marker marker) {
            return null;
        }

        private void render(Marker marker, View view) {
            // Set title and snippet to appropriate TextViews
            TextView titleView = view.findViewById(R.id.title);
            TextView snippetView = view.findViewById(R.id.snippet);

            if (titleView != null) {
                titleView.setText(marker.getTitle());
            }

            if (snippetView != null) {
                snippetView.setText(marker.getSnippet());
            }
        }
    }
}