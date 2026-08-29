package com.example.deepweb.model

data class DeepWebLink(
    val name: String,
    val url: String,
    val description: String,
    val category: String
)

val sampleLinks = listOf(
    DeepWebLink("Tor Check", "https://check.torproject.org/", "Verifica si estás conectado a la red Tor.", "Tools"),
    DeepWebLink("DuckDuckGo Onion", "https://duckduckgogg42xjoc72x3sjasowoarfbgcmvfima3t6bcqnpx6ad.onion/", "Search engine that doesn't track you.", "Search"),
    DeepWebLink("Torch", "http://torchdeoksuqptot.onion/", "One of the oldest search engines on the Tor network.", "Search"),
    DeepWebLink("The Hidden Wiki", "http://zqktlwiu7jtvo6g9.onion/wiki/Main_Page", "A directory of onion links.", "Directory"),
    DeepWebLink("Imperial Library", "http://xfmro77i3lixucja.onion/", "Open-source repository for scanning and indexing books.", "Library"),
    DeepWebLink("ProtonMail", "https://protonmailrmez3lotccipshtotoeabms5d4thqnc2exyga4cdb34ada.onion/", "Secure email service.", "Communication"),
    DeepWebLink("SecureDrop", "http://securedrop.onion/", "Whistleblower submission system.", "Security")
)
