package com.example.bbshapp.ui

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.utils.WindowSizeProvider
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold {
                val context = LocalContext.current
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    BroadcastEntryPoint::class.java
                )
                val windowSizeProvider = entryPoint.windowSizeProvider()
                val windowSizeClass = calculateWindowSizeClass(this)
                windowSizeProvider.setScreenSizeClass(windowSizeClass)
                RootNavGraph(this)
            }
        }
    }
}
