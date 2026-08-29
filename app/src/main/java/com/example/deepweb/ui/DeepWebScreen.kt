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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.deepweb.model.BookmarkManager
import com.example.deepweb.model.DeepWebLink
import com.example.deepweb.model.sampleLinks
import com.example.deepweb.ui.components.BrowserView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepWebScreen() {
    val context = LocalContext.current
    val webAppUrl = "https://deepweb-nav-95be7.web.app"
    var currentUrl by remember { mutableStateOf<String?>(webAppUrl) }
    var showProxyInfo by remember { mutableStateOf(false) }
    
    val bookmarkManager = remember { BookmarkManager(context) }
    var bookmarks by remember { mutableStateOf(bookmarkManager.getBookmarks()) }
    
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
                DirectoryScreen(
                    bookmarks = bookmarks,
                    onLinkClick = { currentUrl = it.url },
                    onDeleteBookmark = { url ->
                        bookmarkManager.removeBookmark(url)
                        bookmarks = bookmarkManager.getBookmarks()
                    }
                )
            } else {
                BrowserView(
                    url = currentUrl!!,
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
fun DirectoryScreen(
    bookmarks: List<DeepWebLink>,
    onLinkClick: (DeepWebLink) -> Unit,
    onDeleteBookmark: (String) -> Unit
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
