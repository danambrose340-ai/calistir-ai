package ai.calistir.app.theme

import ai.calistir.core.model.Theme
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeStore by preferencesDataStore(name = "theme")

/** Theme switch is a DataStore write plus recomposition, never a recreate. */
class ThemeStore(private val context: Context) {

    val theme: Flow<Theme> = context.themeStore.data.map { prefs ->
        Theme.fromId(prefs[KEY] ?: "") ?: Theme.default
    }

    suspend fun select(theme: Theme) {
        context.themeStore.edit { it[KEY] = theme.id }
    }

    private companion object {
        val KEY = stringPreferencesKey("theme.id")
    }
}
