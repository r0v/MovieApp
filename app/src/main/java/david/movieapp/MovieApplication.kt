package david.movieapp

import android.app.Application
import david.movieapp.data.local.MovieDatabase
import david.movieapp.data.preferences.UserPreferencesManager
import david.movieapp.data.remote.RetrofitInstance
import david.movieapp.data.repository.MovieRepository

class MovieApplication : Application() {
    private val database by lazy { MovieDatabase.getDatabase(this) }
    val repository by lazy { MovieRepository(RetrofitInstance.api, database.movieDao()) }
    val prefsManager by lazy { UserPreferencesManager(this) }
}