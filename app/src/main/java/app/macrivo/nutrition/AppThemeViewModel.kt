package app.macrivo.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.macrivo.nutrition.data.datastore.AppPrefManager
import app.macrivo.nutrition.domain.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppThemeViewModel @Inject constructor(
    appPrefManager: AppPrefManager,
) : ViewModel() {

    val themeMode = appPrefManager.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeMode.SYSTEM,
    )
}
