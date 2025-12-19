
package com.seuapp.voleystats.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.seuapp.voleystats.ui.screens.ChartsScreen
import com.seuapp.voleystats.viewmodel.StatsViewModel

class ChartsActivityCompose : ComponentActivity() {
    private val vm: StatsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChartsScreen(vm) }
    }
}
