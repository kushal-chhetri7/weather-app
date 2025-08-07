package com.kushal.weatherapplication;


import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kushal.weatherapplication.adapter.ForecastAdapter;
import com.kushal.weatherapplication.model.ForecastResponse;
import com.kushal.weatherapplication.viewmodel.WeatherViewModel;

public class WeatherForecastActivity extends AppCompatActivity {

    private WeatherViewModel weatherViewModel;
    private RecyclerView recyclerView;
    private ForecastAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvLocationName;
    private TextView tvEmptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_forecast);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("5-Day Forecast");
        }

        // Initialize views
        recyclerView = findViewById(R.id.recycler_view_forecast);
        progressBar = findViewById(R.id.progress_bar);
        tvLocationName = findViewById(R.id.tv_location_name);
        tvEmptyView = findViewById(R.id.tv_empty_view);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ForecastAdapter();
        recyclerView.setAdapter(adapter);

        // Initialize ViewModel
        weatherViewModel = new ViewModelProvider(this).get(WeatherViewModel.class);

        // Get location coordinates from intent
        double latitude = getIntent().getDoubleExtra("latitude", 0);
        double longitude = getIntent().getDoubleExtra("longitude", 0);

        // Load forecast data
        loadForecastData(latitude, longitude);
    }

    private void loadForecastData(double latitude, double longitude) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmptyView.setVisibility(View.GONE);

        weatherViewModel.getForecast(latitude, longitude).observe(this, forecastResponse -> {
            progressBar.setVisibility(View.GONE);

            if (forecastResponse != null) {
                tvLocationName.setText(forecastResponse.getCity().getName());

                if (forecastResponse.getList() != null && !forecastResponse.getList().isEmpty()) {
                    adapter.setForecasts(forecastResponse.getList());
                    recyclerView.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyView.setText(R.string.no_forecast_data);
                    tvEmptyView.setVisibility(View.VISIBLE);
                }
            } else {
                tvEmptyView.setText(R.string.error_loading_forecast);
                tvEmptyView.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Failed to load forecast data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}