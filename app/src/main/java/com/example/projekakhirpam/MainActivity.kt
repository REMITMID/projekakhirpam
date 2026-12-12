package com.example.projekakhirpam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.projekakhirpam.core.network.SupabaseProvider
import com.example.projekakhirpam.data.repository.AktivitasRepositoryImpl
import com.example.projekakhirpam.data.repository.AuthRepositoryImpl
import com.example.projekakhirpam.data.repository.CatatanRepositoryImpl
import com.example.projekakhirpam.data.repository.DosenRepositoryImpl
import com.example.projekakhirpam.data.repository.ReferensiRepositoryImpl
import com.example.projekakhirpam.presentation.aktivitas.AktivitasViewModel
import com.example.projekakhirpam.presentation.auth.AuthViewModel
import com.example.projekakhirpam.presentation.dosen.DosenViewModel
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiViewModel
import com.example.projekakhirpam.presentation.theme.AksaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val supabase = SupabaseProvider.client
        val authRepository = AuthRepositoryImpl(supabase)
        val aktivitasRepository = AktivitasRepositoryImpl(supabase)
        val referensiRepository = ReferensiRepositoryImpl(supabase)
        val catatanRepository = CatatanRepositoryImpl(supabase)
        val dosenRepository = DosenRepositoryImpl(supabase)

        val authViewModel = AuthViewModel(authRepository)
        val aktivitasViewModel = AktivitasViewModel(aktivitasRepository)
        val referensiViewModel = ReferensiViewModel(referensiRepository)
        val dosenViewModel = DosenViewModel(dosenRepository)

        val appearancePrefs = getSharedPreferences("appearance", MODE_PRIVATE)
        setContent {
            var themeMode by rememberSaveable {
                mutableStateOf(appearancePrefs.getString("theme_mode", "system") ?: "system")
            }
            AksaTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        aktivitasViewModel = aktivitasViewModel,
                        referensiViewModel = referensiViewModel,
                        authRepository = authRepository,
                        catatanRepository = catatanRepository,
                        dosenViewModel = dosenViewModel,
                        themeMode = themeMode,
                        onThemeModeChange = { selectedMode ->
                            themeMode = selectedMode
                            appearancePrefs.edit().putString("theme_mode", selectedMode).apply()
                        }
                    )
                }
            }
        }
    }
}
