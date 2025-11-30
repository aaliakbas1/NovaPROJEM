package com.nova.app.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.app.data.FilterOptions
import com.nova.app.data.Profile
import com.nova.app.data.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: android.app.Application) : androidx.lifecycle.AndroidViewModel(application) {

    private val _profiles = MutableStateFlow<List<Profile>>(emptyList())
    val profiles: StateFlow<List<Profile>> = _profiles.asStateFlow()

    private val _filterOptions = MutableStateFlow(FilterOptions())
    val filterOptions: StateFlow<FilterOptions> = _filterOptions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val locationManager = com.nova.app.domain.LocationManager(application)

    init {
        fetchProfiles()
    }

    fun updateFilters(newFilters: FilterOptions) {
        _filterOptions.value = newFilters
        fetchProfiles()
    }

    fun fetchProfiles() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Get Current Location
                val location = locationManager.getCurrentLocation()
                
                // 2. Update User Location in Supabase (if logged in)
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser != null && location != null) {
                    try {
                        SupabaseClient.client.postgrest["profiles"].update(
                            mapOf("latitude" to location.latitude, "longitude" to location.longitude)
                        ) {
                            filter {
                                eq("id", currentUser.id)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("HomeViewModel", "Failed to update location", e)
                    }
                }

                val filters = _filterOptions.value
                val client = SupabaseClient.client

                var fetchedProfiles = client.postgrest["profiles"].select {
                    // Basic Filters
                    if (filters.genderPreference != "All") {
                        filter {
                            eq("gender", filters.genderPreference)
                        }
                    }

                    // Niche Filters
                    filters.sleepChronotype?.let {
                        filter {
                            eq("sleep_chronotype", it)
                        }
                    }
                    filters.loveLanguage?.let {
                        filter {
                            eq("love_language", it)
                        }
                    }
                    filters.communicationStyle?.let {
                        filter {
                            eq("communication_style", it)
                        }
                    }
                    
                    // Zodiac (List check)
                    if (filters.zodiacSign.isNotEmpty()) {
                        filter {
                            isIn("zodiac_sign", filters.zodiacSign)
                        }
                    }
                }.decodeList<Profile>()
                
                // 3. Filter by Distance (Client-side)
                if (location != null) {
                    fetchedProfiles = fetchedProfiles.filter { profile ->
                        if (profile.latitude != null && profile.longitude != null) {
                            val distance = locationManager.calculateDistance(
                                location.latitude, location.longitude,
                                profile.latitude, profile.longitude
                            )
                            distance <= filters.maxDistance
                        } else {
                            false // Hide profiles without location if we have location
                        }
                    }
                }
                
                _profiles.value = fetchedProfiles

            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching profiles", e)
                e.printStackTrace()
                // Fallback to mock data for testing UI
                _profiles.value = com.nova.app.data.mockProfiles
            } finally {
                _isLoading.value = false
                if (_profiles.value.isEmpty()) {
                     _profiles.value = com.nova.app.data.mockProfiles
                }
            }
        }
    }
    fun onSwipeLeft(profile: Profile) {
        // Pass logic
        removeTopProfile()
        // TODO: Send "Pass" to backend
    }

    fun onSwipeRight(profile: Profile) {
        // Like logic
        removeTopProfile()
        // TODO: Send "Like" to backend
    }

    fun onSuperLike(profile: Profile) {
        // Super Like logic
        removeTopProfile()
        // TODO: Send "Super Like" to backend
    }

    private fun removeTopProfile() {
        val currentList = _profiles.value.toMutableList()
        if (currentList.isNotEmpty()) {
            currentList.removeAt(0)
            _profiles.value = currentList
        }
    }
}
