package david.movieapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import david.movieapp.data.preferences.UserPreferencesManager
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val prefsManager: UserPreferencesManager
) : ViewModel() {

    val darkMode = prefsManager.darkMode
    val gridView = prefsManager.gridView

    fun saveDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.saveDarkMode(enabled)
        }
    }

    fun saveGridView(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.saveGridView(enabled)
        }
    }
}

class SettingsViewModelFactory(
    private val prefsManager: UserPreferencesManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(prefsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
