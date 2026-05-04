package com.example.autoaid.view;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.autoaid.R;
import com.example.autoaid.databinding.ActivityMainBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private GeoPoint currentUserLocation;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ProgressDialog progressDialog;
    private final List<Marker> poiMarkers = new ArrayList<>();
    private Marker userMarker;
    private String pendingSearchType = null;

    private static final String[] MIRRORS = {
            "https://overpass.kumi.systems/api/interpreter",
            "https://overpass-api.de/api/interpreter",
            "https://overpass.osm.ch/api/interpreter"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid_prefs", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue("com.example.autoaid");

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences("AutoAidPrefs", MODE_PRIVATE);
        if (prefs.getString("logged_in_email", null) == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initMap();

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        checkLocationPermission();

        setupListeners();
    }

    private void initMap() {
        binding.map.setTileSource(TileSourceFactory.MAPNIK);
        binding.map.setMultiTouchControls(true);
        binding.map.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.ALWAYS);
        
        GeoPoint startPoint = new GeoPoint(19.0760, 72.8777);
        binding.map.getController().setZoom(15.0);
        binding.map.getController().setCenter(startPoint);

        MapEventsReceiver mReceive = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                InfoWindow.closeAllInfoWindowsOn(binding.map);
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        };
        MapEventsOverlay evOverlay = new MapEventsOverlay(mReceive);
        binding.map.getOverlays().add(evOverlay);
    }

    private void setupListeners() {
        binding.btnEmergency.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:100"));
            startActivity(callIntent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        binding.btnLocShare.setOnClickListener(v -> {
            if (currentUserLocation != null) {
                String uri = "https://www.google.com/maps?q=" + currentUserLocation.getLatitude() + "," + currentUserLocation.getLongitude();
                String message = "EMERGENCY! My vehicle has broken down. Please help at: " + uri;
                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, message);
                sendIntent.setType("text/plain");
                startActivity(Intent.createChooser(sendIntent, "Share Location"));
            } else {
                Toast.makeText(this, "Location unavailable", Toast.LENGTH_SHORT).show();
            }
        });

        binding.fabMyLocation.setOnClickListener(v -> {
            if (currentUserLocation != null) {
                binding.map.getController().animateTo(currentUserLocation);
                binding.map.getController().setZoom(18.0);
            } else {
                checkLocationPermission();
            }
        });

        binding.btnMenuLauncher.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, MenuActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        binding.spinnerPoi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view != null && view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.BLACK);
                }
                
                String selected = parent.getItemAtPosition(position).toString();
                if (position > 0) {
                    fetchRealNearbyPlaces(selected);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        View.OnClickListener serviceClickListener = v -> {
            String serviceName = "";
            int id = v.getId();
            if (id == binding.cardFlatTire.getId()) serviceName = "Flat Tire";
            else if (id == binding.cardBattery.getId()) serviceName = "Battery Jump";
            else if (id == binding.cardEngine.getId()) serviceName = "Engine Issue";
            else if (id == binding.cardTowTruck.getId()) serviceName = "Towing Service";
            else if (id == binding.cardLockout.getId()) serviceName = "Lockout Help";
            else if (id == binding.cardAccident.getId()) serviceName = "Accident Help";

            Intent intent = new Intent(MainActivity.this, ServiceDetailActivity.class);
            intent.putExtra("service_name", serviceName);
            if (currentUserLocation != null) {
                intent.putExtra("lat", currentUserLocation.getLatitude());
                intent.putExtra("lon", currentUserLocation.getLongitude());
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        };

        binding.cardFlatTire.setOnClickListener(serviceClickListener);
        binding.cardBattery.setOnClickListener(serviceClickListener);
        binding.cardEngine.setOnClickListener(serviceClickListener);
        binding.cardTowTruck.setOnClickListener(serviceClickListener);
        binding.cardLockout.setOnClickListener(serviceClickListener);
        binding.cardAccident.setOnClickListener(serviceClickListener);
    }

    private void fetchRealNearbyPlaces(String type) {
        fetchRealNearbyPlaces(type, 0);
    }

    private void fetchRealNearbyPlaces(String type, int mirrorIndex) {
        if (mirrorIndex == 0) {
            InfoWindow.closeAllInfoWindowsOn(binding.map);
        }

        if (currentUserLocation == null) {
            pendingSearchType = type;
            getLastLocation();
            Toast.makeText(this, "Waiting for GPS... will search automatically.", Toast.LENGTH_SHORT).show();
            return;
        }

        String tag = "";
        if (type.contains("Hospital")) tag = "[amenity=hospital]";
        else if (type.contains("Police")) tag = "[amenity=police]";
        else if (type.contains("Garage")) tag = "[shop=car_repair]";
        else if (type.contains("Petrol")) tag = "[amenity=fuel]";

        if (tag.isEmpty()) return;

        if (progressDialog == null || !progressDialog.isShowing()) {
            progressDialog = new ProgressDialog(this);
            progressDialog.setCancelable(false);
            progressDialog.show();
        }
        progressDialog.setMessage("Searching for " + type + " (Attempt " + (mirrorIndex + 1) + ")...");

        final String finalTag = tag;
        final double lat = currentUserLocation.getLatitude();
        final double lon = currentUserLocation.getLongitude();

        executorService.execute(() -> {
            try {
                // Optimized Query: 2km radius and 15s internal timeout
                String query = "[out:json][timeout:15];node(around:2000," + lat + "," + lon + ")" + finalTag + ";out;";
                URL url = new URL(MIRRORS[mirrorIndex] + "?data=" + Uri.encode(query));
                
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "AutoAid-App-Project");
                // Timeout Fix: 15 seconds
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray elements = jsonResponse.getJSONArray("elements");

                    mainHandler.post(() -> {
                        if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                        renderMarkers(elements, type);
                        pendingSearchType = null;
                    });
                } else if (responseCode == 504 || responseCode == 429) {
                    handleFailover(type, mirrorIndex);
                } else {
                    Log.e("Overpass", "Error Code: " + responseCode);
                    mainHandler.post(() -> {
                        if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                        Toast.makeText(MainActivity.this, "API Error: " + responseCode, Toast.LENGTH_SHORT).show();
                        pendingSearchType = null;
                    });
                }
            } catch (Exception e) {
                Log.e("Overpass", "Exception: " + e.getMessage());
                handleFailover(type, mirrorIndex);
            }
        });
    }

    private void handleFailover(String type, int mirrorIndex) {
        if (mirrorIndex + 1 < MIRRORS.length) {
            mainHandler.post(() -> fetchRealNearbyPlaces(type, mirrorIndex + 1));
        } else {
            mainHandler.post(() -> {
                if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                Toast.makeText(MainActivity.this, "Network timeout. All mirrors failed.", Toast.LENGTH_SHORT).show();
                pendingSearchType = null;
            });
        }
    }

    private void renderMarkers(JSONArray elements, String type) {
        for (Marker m : poiMarkers) binding.map.getOverlays().remove(m);
        poiMarkers.clear();

        Drawable icon = null;
        try {
            if (type.contains("Hospital")) icon = ContextCompat.getDrawable(this, R.drawable.ic_hospital);
            else if (type.contains("Police")) icon = ContextCompat.getDrawable(this, R.drawable.ic_police);
            else if (type.contains("Garage")) icon = ContextCompat.getDrawable(this, R.drawable.ic_garage);
            else if (type.contains("Petrol")) icon = ContextCompat.getDrawable(this, R.drawable.ic_petrol);
        } catch (Exception e) {
            Log.e("IconLoad", "Vector not found: " + e.getMessage());
        }

        if (icon == null) icon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_compass);

        try {
            for (int i = 0; i < elements.length(); i++) {
                JSONObject element = elements.getJSONObject(i);
                double lat = element.getDouble("lat");
                double lon = element.getDouble("lon");
                String name = "Nearby " + type;
                if (element.has("tags")) {
                    JSONObject tags = element.getJSONObject("tags");
                    if (tags.has("name")) name = tags.getString("name");
                }

                Marker m = new Marker(binding.map);
                m.setPosition(new GeoPoint(lat, lon));
                m.setTitle(name);
                m.setIcon(icon);
                m.setInfoWindow(new CustomInfoWindow(binding.map, name, lat, lon));
                binding.map.getOverlays().add(m);
                poiMarkers.add(m);
            }
        } catch (Exception e) {
            Log.e("Markers", "Parse error: " + e.getMessage());
        }

        binding.map.getController().animateTo(currentUserLocation);
        binding.map.invalidate();
        Toast.makeText(this, "Found " + elements.length() + " results", Toast.LENGTH_SHORT).show();
    }

    private class CustomInfoWindow extends InfoWindow {
        private String name;
        private double lat, lon;

        public CustomInfoWindow(org.osmdroid.views.MapView mapView, String name, double lat, double lon) {
            super(R.layout.info_window_layout, mapView);
            this.name = name;
            this.lat = lat;
            this.lon = lon;
        }

        @Override
        public void onOpen(Object item) {
            TextView title = mView.findViewById(R.id.info_title);
            Button btnNav = mView.findViewById(R.id.btn_get_directions);
            title.setText(name);
            btnNav.setOnClickListener(v -> {
                String uri = "google.navigation:q=" + lat + "," + lon;
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + lat + "," + lon)));
                }
            });
        }
        @Override public void onClose() {}
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLastLocation();
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    currentUserLocation = new GeoPoint(location.getLatitude(), location.getLongitude());
                    updateUserMarker();
                    if (pendingSearchType != null) {
                        fetchRealNearbyPlaces(pendingSearchType);
                    }
                }
            });
        }
    }

    private void updateUserMarker() {
        if (userMarker != null) binding.map.getOverlays().remove(userMarker);
        userMarker = new Marker(binding.map);
        userMarker.setPosition(currentUserLocation);
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        userMarker.setTitle("You are here");
        
        Drawable icon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_mylocation);
        if (icon != null) {
            icon.setTint(Color.RED);
            userMarker.setIcon(icon);
        }

        binding.map.getOverlays().add(userMarker);
        binding.map.getController().animateTo(currentUserLocation);
        binding.map.getController().setZoom(17.0);
        binding.map.invalidate();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLastLocation();
        }
    }

    @Override public void onResume() { super.onResume(); binding.map.onResume(); }
    @Override public void onPause() { super.onPause(); binding.map.onPause(); }
}
