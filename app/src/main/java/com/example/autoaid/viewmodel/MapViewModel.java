package com.example.autoaid.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * ViewModel for handling Map and Location data.
 * This class will eventually interface with Firebase to fetch nearby service providers.
 */
public class MapViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isSearching = new MutableLiveData<>(false);

    public LiveData<Boolean> getIsSearching() {
        return isSearching;
    }

    public void startServiceSearch(String serviceType) {
        // Logic to trigger searching for the specific service
        isSearching.setValue(true);
        
        // Mocking a delay for the search process
        new android.os.Handler().postDelayed(() -> {
            isSearching.setValue(false);
        }, 3000);
    }
}
