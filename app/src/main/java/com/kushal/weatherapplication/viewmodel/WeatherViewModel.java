package com.kushal.weatherapplication.viewmodel;


import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kushal.weatherapplication.model.CurrentWeather;
import com.kushal.weatherapplication.model.ForecastResponse;
import com.kushal.weatherapplication.util.ApiClient;
import com.kushal.weatherapplication.util.ApiInterface;
import com.kushal.weatherapplication.util.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeatherViewModel extends AndroidViewModel {

    private static final String TAG = WeatherViewModel.class.getSimpleName();
    private final ApiInterface apiInterface;

    public WeatherViewModel(@NonNull Application application) {
        super(application);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
    }

    public LiveData<CurrentWeather> getCurrentWeather(double latitude, double longitude) {
        MutableLiveData<CurrentWeather> data = new MutableLiveData<>();

        apiInterface.getCurrentWeather(latitude, longitude, Constants.WEATHER_API_KEY)
                .enqueue(new Callback<CurrentWeather>() {
                    @Override
                    public void onResponse(Call<CurrentWeather> call, Response<CurrentWeather> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            data.setValue(response.body());
                        } else {
                            Log.e(TAG, "API error: " + response.code());
                            data.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<CurrentWeather> call, Throwable t) {
                        Log.e(TAG, "Network error: " + t.getMessage());
                        data.setValue(null);
                    }
                });

        return data;
    }

    public LiveData<ForecastResponse> getForecast(double latitude, double longitude) {
        MutableLiveData<ForecastResponse> data = new MutableLiveData<>();

        apiInterface.getForecast(latitude, longitude, Constants.WEATHER_API_KEY)
                .enqueue(new Callback<ForecastResponse>() {
                    @Override
                    public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            data.setValue(response.body());
                        } else {
                            Log.e(TAG, "API error: " + response.code());
                            data.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<ForecastResponse> call, Throwable t) {
                        Log.e(TAG, "Network error: " + t.getMessage());
                        data.setValue(null);
                    }
                });

        return data;
    }
}
