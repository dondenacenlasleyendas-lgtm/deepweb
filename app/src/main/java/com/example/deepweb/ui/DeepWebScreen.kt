package com.example.deepweb.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.deepweb.model.BookmarkManager
import com.example.deepweb.model.DeepWebLink
import com.example.deepweb.model.HistoryItem
import com.example.deepweb.model.HistoryManager
import com.example.deepweb.model.sampleLinks
import com.example.deepweb.ui.components.BrowserView
import com.example.deepweb.ui.theme.DeepwebTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepWebScreen() {
    val context = LocalContext.current
    val webAppUrl = "https://deepweb-nav-95be7.web.app"
    var currentUrl by remember { mutableStateOf<String?>(null) }
    var showProxyInfo by remember { mutableStateOf(false) }
    var useTorProxy by remember { mutableStateOf(false) } // Default to false for better compatibility
    var selectedGateway by remember { mutableStateOf(".onion.ly") }
    
    val bookmarkManager = remember { BookmarkManager(context) }
    var bookmarks by remember { mutableStateOf(bookmarkManager.getBookmarks()) }
    
    val historyManager = remember { HistoryManager(context) }
    var historyItems by remember { mutableStateOf(historyManager.getHistory()) }
    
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
                    var showGatewayMenu by remember { mutableStateOf(false) }
                    
                    Box {
                        IconButton(onClick = { showGatewayMenu = true }) {
                            Icon(Icons.Default.SettingsInputComponent, contentDescription = "Gateway")
                        }
                        DropdownMenu(
                            expanded = showGatewayMenu,
                            onDismissRequest = { showGatewayMenu = false }
                        ) {
                            val gateways = listOf(".onion.ly", ".onion.pet", ".onion.ws", ".onion.dog", ".onion.sh")
                            gateways.forEach { gw ->
                                DropdownMenuItem(
                                    text = { Text(gw) },
                                    onClick = {
                                        selectedGateway = gw
                                        showGatewayMenu = false
                                        if (!useTorProxy && currentUrl != null) {
                                            val temp = currentUrl
                                            currentUrl = null
                                            currentUrl = temp
                                        }
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = {
                        useTorProxy = !useTorProxy
                    }) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = "Toggle Proxy",
                            tint = if (useTorProxy) Color.Green else Color.Gray
                        )
                    }
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl ?: webAppUrl))
                        context.startActivity(intent)
                    }) {
                        Icon(
                            Icons.Default.OpenInBrowser,
                            contentDescription = "Abrir en Chrome",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = { currentUrl = "https://check.torproject.org/" }) {
                        Icon(
                            Icons.Default.Info, 
                            contentDescription = "Check Tor",
                            tint = if (isOrbotInstalled) Color.Green else Color.Red
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (currentUrl == null) {
                DirectoryScreen(
                    bookmarks = bookmarks,
                    history = historyItems,
                    onLinkClick = { 
                        currentUrl = it.url 
                        historyManager.addVisit(it.url, it.name)
                        historyItems = historyManager.getHistory()
                    },
                    onDeleteBookmark = { url ->
                        bookmarkManager.removeBookmark(url)
                        bookmarks = bookmarkManager.getBookmarks()
                    },
                    onClearHistory = {
                        historyManager.clearHistory()
                        historyItems = historyManager.getHistory()
                    }
                )
            } else {
                BrowserView(
                    url = currentUrl!!,
                    useProxy = useTorProxy,
                    gateway = selectedGateway,
                    onAddBookmark = { url, title ->
                        bookmarkManager.addBookmark(DeepWebLink(title, url, "Marcador guardado", "Personal"))
                        bookmarks = bookmarkManager.getBookmarks()
                    }
                )
            }

            if (showProxyInfo) {
                AlertDialog(
                    onDismissRequest = { showProxyInfo = false },
                    title = { Text("Tor Proxy required") },
                    text = {
                        Text("Esta app está configurada para usar un proxy en 127.0.0.1:8118 (Orbot HTTP). Asegúrate de tener Orbot ejecutándose con el modo VPN o el Proxy HTTP activado para navegar por enlaces .onion.")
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
fun DirectoryScreen(
    bookmarks: List<DeepWebLink>,
    history: List<HistoryItem>,
    onLinkClick: (DeepWebLink) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var customUrl by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSearchEngine by remember { mutableStateOf("DuckDuckGo") }

    val searchEngines = mapOf(
        "DuckDuckGo" to "https://duckduckgogg42xjoc72x3sjasowoarfbgcmvfima3t6bcqnpx6ad.onion/?q=",
        "Torch" to "http://xmh57jrknzkhv6y3ls3ubcy6nelfq7icnhtdz2ouda4c7qoeve4cc4yd.onion/search.php?q=",
        "Ahmia" to "http://juhanur2ikgrzgejnq2drubuz43ibzsurznb3y3n5q3gmcy3ovbbaid.onion/search/?q=",
        "Haystack" to "http://haystak5njsu5uuy.onion/?q="
    )

    val filteredLinks = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            sampleLinks
        } else {
            sampleLinks.filter { 
                it.name.contains(searchQuery, ignoreCase = true) || 
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Navegador DeepWeb Avanzado",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar en el directorio o en la Deep Web...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )
            
            if (searchQuery.isNotBlank()) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Motores de búsqueda .onion:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        searchEngines.keys.forEach { engine ->
                            FilterChip(
                                selected = selectedSearchEngine == engine,
                                onClick = { selectedSearchEngine = engine },
                                label = { Text(engine) }
                            )
                        }
                    }
                    
                    Button(
                        onClick = { 
                            val baseUrl = searchEngines[selectedSearchEngine]
                            val searchUrl = "$baseUrl${searchQuery}"
                            onLinkClick(DeepWebLink(selectedSearchEngine, searchUrl, "Buscando $searchQuery", "Search"))
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("Buscar '$searchQuery' en $selectedSearchEngine")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = customUrl,
                onValueChange = { customUrl = it },
                label = { Text("URL .onion directa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { if (customUrl.isNotEmpty()) onLinkClick(DeepWebLink("Custom", customUrl, "", "")) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Ir")
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (history.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Historial Reciente (Cifrado)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    IconButton(onClick = onClearHistory) {
                        Icon(Icons.Default.Delete, contentDescription = "Borrar historial", tint = Color.Gray)
                    }
                }
            }
            items(history.take(5)) { item ->
                HistoryCard(item = item, onClick = { onLinkClick(DeepWebLink(item.title, item.url, "", "History")) })
            }
        }

        if (bookmarks.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Text(
                    "Marcadores Guardados (Cifrados)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Magenta,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(bookmarks) { bookmark ->
                BookmarkCard(link = bookmark, onClick = { onLinkClick(bookmark) }, onDelete = { onDeleteBookmark(bookmark.url) })
            }
        }

        if (filteredLinks.isEmpty() && searchQuery.isNotBlank()) {
            item {
                Text(
                    "No se encontraron resultados locales. Intenta usar el botón de búsqueda arriba.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }

        val categories = filteredLinks.groupBy { it.category }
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
fun BookmarkCard(link: DeepWebLink, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text(link.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(link.url, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar marcador", tint = MaterialTheme.colorScheme.error)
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

@Composable
fun HistoryCard(item: HistoryItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(item.url, style = MaterialTheme.typography.labelSmall, color = Color.Gray, maxLines = 1)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DirectoryScreenPreview() {
    DeepwebTheme {
        DirectoryScreen(
            bookmarks = listOf(),
            history = listOf(HistoryItem("http://example.onion", "Example Site")),
            onLinkClick = {},
            onDeleteBookmark = {},
            onClearHistory = {}
        )
    }
}
