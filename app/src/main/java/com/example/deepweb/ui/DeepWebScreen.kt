package com.example.deepweb.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.deepweb.model.DeepWebLink
import com.example.deepweb.model.sampleLinks
import com.example.deepweb.ui.components.BrowserView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepWebScreen() {
    val context = LocalContext.current
    var currentUrl by remember { mutableStateOf<String?>(null) }
    var showProxyInfo by remember { mutableStateOf(false) }
    
    // Check if Orbot is installed via Package Manager fallback
    val isOrbotInstalled = remember {
        try {
            context.packageManager.getPackageInfo("org.torproject.android", 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (currentUrl == null) "DeepWeb Navigator" else "Browser") },
                navigationIcon = {
                    if (currentUrl != null) {
                        IconButton(onClick = { currentUrl = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { currentUrl = "https://check.torproject.org/" }) {
                        Icon(
                            Icons.Default.Info, 
                            contentDescription = "Check Tor",
                            tint = if (isOrbotInstalled) Color.Green else Color.Red
                        )
                    }
                    IconButton(onClick = {
                        if (!isOrbotInstalled) {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("market://details?id=org.torproject.android")
                            }
                            context.startActivity(intent)
                        } else {
                            val intent = Intent("org.torproject.android.intent.action.START").apply {
                                setPackage("org.torproject.android")
                            }
                            context.startActivity(intent)
                        }
                    }) {
                        Icon(
                            Icons.Default.Security, 
                            contentDescription = "Tor Control",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (currentUrl == null) {
                DirectoryScreen { currentUrl = it.url }
            } else {
                BrowserView(url = currentUrl!!)
            }

            if (showProxyInfo) {
                AlertDialog(
                    onDismissRequest = { showProxyInfo = false },
                    title = { Text("Tor Proxy required") },
                    text = {
                        Text("Esta app está configurada para usar un proxy en 127.0.0.1:9050. Asegúrate de tener Orbot ejecutándose para navegar por enlaces .onion.")
                    },
                    confirmButton = {
                        TextButton(onClick = { showProxyInfo = false }) {
                            Text("Entendido")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun DirectoryScreen(onLinkClick: (DeepWebLink) -> Unit) {
    var customUrl by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Facilitador de Navegación DeepWeb",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                "Directorio de enlaces seguros y navegación anónima.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            OutlinedTextField(
                value = customUrl,
                onValueChange = { customUrl = it },
                label = { Text("Ingresar URL .onion") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    TextButton(onClick = { if (customUrl.isNotEmpty()) onLinkClick(DeepWebLink("Custom", customUrl, "", "")) }) {
                        Text("Ir")
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        val categories = sampleLinks.groupBy { it.category }
        categories.forEach { (category, links) ->
            item {
                Text(
                    category,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(links) { link ->
                LinkCard(link = link, onClick = { onLinkClick(link) })
            }
        }
    }
}

@Composable
fun LinkCard(link: DeepWebLink, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(link.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(link.description, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                link.url,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1
            )
        }
    }
}
