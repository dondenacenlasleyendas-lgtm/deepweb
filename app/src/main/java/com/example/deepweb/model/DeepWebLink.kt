package com.example.deepweb.model

data class DeepWebLink(
    val name: String,
    val url: String,
    val description: String,
    val category: String
)

val sampleLinks = listOf(
    DeepWebLink("Tor Check", "https://check.torproject.org/", "Verifica si estás conectado a la red Tor.", "Tools"),
    DeepWebLink("The Hidden Wiki V3", "http://zqktlwiu7jtvo6g9.onion/wiki/Main_Page", "El directorio más famoso (Versión V3).", "Directory"),
    DeepWebLink("DuckDuckGo V3", "https://duckduckgogg42xjoc72x3sjasowoarfbgcmvfima3t6bcqnpx6ad.onion/", "Buscador privado (Versión V3).", "Search"),
    DeepWebLink("Ahmia V3", "http://juhanur2ikgrzgejnq2drubuz43ibzsurznb3y3n5q3gmcy3ovbbaid.onion/", "Buscador de nodos V3 activos.", "Search"),
    DeepWebLink("Torch V3", "http://xmh57jrknzkhv6y3ls3ubcy6nelfq7icnhtdz2ouda4c7qoeve4cc4yd.onion/", "El buscador más grande de la red Tor.", "Search"),
    DeepWebLink("Imperial Library", "http://xfmro77i3lixucja.onion/", "Biblioteca masiva de libros en la Deep Web.", "Library"),
    DeepWebLink("ProtonMail Tor", "https://protonmailrmez3lotccipshtotoeabms5d4thqnc2exyga4cdb34ada.onion/", "Correo cifrado seguro.", "Communication")
)
