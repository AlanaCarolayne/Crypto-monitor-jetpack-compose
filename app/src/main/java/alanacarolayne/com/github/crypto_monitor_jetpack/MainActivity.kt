package alanacarolayne.com.github.crypto_monitor_jetpack

import alanacarolayne.com.github.crypto_monitor_jetpack.service.MercadoBitcoinServiceFactory
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CryptoMonitorApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoMonitorApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    // Tema salvo
    var isDarkTheme by remember {
        mutableStateOf(prefs.getBoolean("is_dark_theme", false))
    }

    val toggleTheme = {
        isDarkTheme = !isDarkTheme
        prefs.edit().putBoolean("is_dark_theme", isDarkTheme).apply()
    }

    // Estados da API
    val scope = rememberCoroutineScope()
    var valueText by remember { mutableStateOf("Carregando...") }
    var dateText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = { CryptoTopBar(onThemeToggle = toggleTheme, isDarkTheme = isDarkTheme) },
            content = { padding ->
                CryptoContent(
                    valueText = valueText,
                    dateText = dateText,
                    isLoading = isLoading,
                    onRefresh = {
                        scope.launch {
                            isLoading = true
                            val result = fetchTicker()
                            valueText = result.first
                            dateText = result.second
                            isLoading = false
                        }
                    },
                    modifier = Modifier.padding(padding)
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoTopBar(onThemeToggle: () -> Unit, isDarkTheme: Boolean) {
    TopAppBar(
        title = { Text(text = "Crypto Monitor") },
        actions = {
            IconButton(onClick = onThemeToggle) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = null
                )
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun CryptoValueText(valueText: String) {
    Text(
        text = valueText,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
fun CryptoContent(
    valueText: String,
    dateText: String,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
        }

        CryptoValueText(valueText)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Cotação do BITCOIN")
        Text(text = dateText)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRefresh) {
            Text(text = "Atualizar")
        }
    }
}

suspend fun fetchTicker(): Pair<String, String> {
    return try {
        val service = MercadoBitcoinServiceFactory().create()
        val response = service.getTicker()

        if (response.isSuccessful) {
            val tickerResponse = response.body()
            val lastValue = tickerResponse?.ticker?.last?.toDoubleOrNull()
            val numberFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
            val valueText = if (lastValue != null) numberFormat.format(lastValue) else "N/A"

            val date = tickerResponse?.ticker?.date?.let { Date(it * 1000L) }
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            val dateText = date?.let { sdf.format(it) } ?: ""

            valueText to dateText
        } else {
            "Erro: ${response.code()}" to ""
        }
    } catch (e: Exception) {
        "Falha: ${e.message}" to ""
    }
}

// ------------------- Previews -------------------

@Preview(showBackground = true)
@Composable
fun CryptoTopBarPreview() {
    CryptoTopBar(onThemeToggle = {}, isDarkTheme = false)
}

@Preview(showBackground = true)
@Composable
fun CryptoContentPreview() {
    CryptoContent("R$ 123.456,78", "25/10/2025 15:30:45", false, {})
}

@Preview(showBackground = true)
@Composable
fun CryptoContentLoadingPreview() {
    CryptoContent("R$ 0,00", "", true, {})
}

@Preview(showBackground = true)
@Composable
fun CryptoMonitorAppPreview() {
    CryptoMonitorApp()
}
