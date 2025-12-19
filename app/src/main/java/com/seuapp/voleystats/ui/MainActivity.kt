
package com.seuapp.voleystats.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.seuapp.voleystats.ui.screens.MatchScreen
import com.seuapp.voleystats.viewmodel.StatsViewModel
import androidx.core.content.FileProvider

class MainActivity : ComponentActivity() {
    private val vm: StatsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface { MatchScreen(vm = vm, onExportCsv = { csv ->
                    val file = kotlin.io.path.createTempFile(directory = cacheDir.toPath(), suffix = "estatisticas_partida.csv").toFile()
                    file.writeText(csv, Charsets.UTF_8)
                    val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(share, "Exportar estatísticas"))
                }) }
            }
        }
    }
}
