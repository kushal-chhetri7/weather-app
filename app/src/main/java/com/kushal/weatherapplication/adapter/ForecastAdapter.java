package com.kushal.weatherapplication.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kushal.weatherapplication.R;
import com.kushal.weatherapplication.model.WeatherItem;
import com.kushal.weatherapplication.util.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder> {

    private List<WeatherItem> forecasts = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM dd, HH:mm", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.forecast_item, parent, false);
        return new ForecastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        WeatherItem forecast = forecasts.get(position);

        // Format date
        Date date = new Date(forecast.getDt() * 1000L);
        holder.tvDateTime.setText(dateFormat.format(date));

        // Set temperature (convert from Kelvin to Celsius)
        double tempCelsius = forecast.getMain().getTemp() - 273.15;
        holder.tvTemperature.setText(String.format(Locale.getDefault(), "%.1f°C", tempCelsius));

        // Set weather description and icon
        String description = forecast.getWeather().get(0).getDescription();
        holder.tvDescription.setText(description.substring(0, 1).toUpperCase() + description.substring(1));

        // Set weather icon
        String iconUrl = Constants.WEATHER_ICON_URL + forecast.getWeather().get(0).getIcon() + ".png";
        Glide.with(holder.ivWeatherIcon.getContext())
                .load(iconUrl)
                .into(holder.ivWeatherIcon);

        // Set additional info
        holder.tvHumidity.setText(String.format(Locale.getDefault(), "%d%%", forecast.getMain().getHumidity()));
        holder.tvWind.setText(String.format(Locale.getDefault(), "%.1f m/s", forecast.getWind().getSpeed()));
    }

    @Override
    public int getItemCount() {
        return forecasts.size();
    }

    public void setForecasts(List<WeatherItem> forecasts) {
        this.forecasts = forecasts;
        notifyDataSetChanged();
    }

    static class ForecastViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateTime;
        TextView tvTemperature;
        TextView tvDescription;
        ImageView ivWeatherIcon;
        TextView tvHumidity;
        TextView tvWind;

        ForecastViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvTemperature = itemView.findViewById(R.id.tv_temperature);
            tvDescription = itemView.findViewById(R.id.tv_description);
            ivWeatherIcon = itemView.findViewById(R.id.iv_weather_icon);
            tvHumidity = itemView.findViewById(R.id.tv_humidity);
            tvWind = itemView.findViewById(R.id.tv_wind);
        }
    }
}