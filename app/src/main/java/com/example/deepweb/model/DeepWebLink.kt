package com.example.deepweb.model

data class DeepWebLink(
    val name: String,
    val url: String,
    val description: String,
    val category: String
)

val sampleLinks = listOf(
    DeepWebLink("Tor Check", "https://check.torproject.org/", "Verifica si estás conectado a la red Tor.", "Tools"),
    DeepWebLink("Web Navigator", "https://deepweb-nav-95be7.web.app", "Versión web de este facilitador.", "Tools"),
    DeepWebLink("DuckDuckGo Onion", "https://duckduckgogg42xjoc72x3sjasowoarfbgcmvfima3t6bcqnpx6ad.onion/", "Buscador privado sin rastreo.", "Search"),
    DeepWebLink("Torch", "http://xmh57jrknzkhv6y3ls3ubcy6nelfq7icnhtdz2ouda4c7qoeve4cc4yd.onion/", "Uno de los buscadores más antiguos y grandes.", "Search"),
    DeepWebLink("Ahmia", "http://juhanur2ikgrzgejnq2drubuz43ibzsurznb3y3n5q3gmcy3ovbbaid.onion/", "Buscador que filtra contenido abusivo.", "Search"),
    DeepWebLink("Haystack", "http://haystak5njsu5uuy.onion/", "Buscador con más de 1.5 billones de páginas indexadas.", "Search"),
    DeepWebLink("The Hidden Wiki", "http://zqktlwiu7jtvo6g9.onion/wiki/Main_Page", "El directorio más famoso de la Deep Web.", "Directory"),
    DeepWebLink("OnionLinks", "http://onionlinks.onion/", "Directorio limpio y actualizado de enlaces .onion.", "Directory"),
    DeepWebLink("Imperial Library", "http://xfmro77i3lixucja.onion/", "Repositorio masivo de libros digitales.", "Library"),
    DeepWebLink("Comic Book Library", "http://rso4y77o7764o6zf.onion/", "Biblioteca de cómics y novelas gráficas.", "Library"),
    DeepWebLink("ProtonMail", "https://protonmailrmez3lotccipshtotoeabms5d4thqnc2exyga4cdb34ada.onion/", "Correo cifrado de alta seguridad.", "Communication"),
    DeepWebLink("Keybase", "http://keybase5wmilz4q.onion/", "Identidad criptográfica y chat seguro.", "Communication"),
    DeepWebLink("SecureDrop", "http://securedrop.onion/", "Sistema de envío de documentos para periodistas.", "Security"),
    DeepWebLink("PrivacyTools", "http://privacytools.onion/", "Recursos y herramientas para proteger tu privacidad.", "Security"),
    DeepWebLink("Exploit Database", "http://exploitdb.onion/", "Base de datos de exploits y vulnerabilidades.", "Hacking"),
    DeepWebLink("Hack Town", "http://hacktown.onion/", "Foro de discusión sobre seguridad y hacking ético.", "Hacking"),
    DeepWebLink("0day Forum", "http://0day.onion/", "Foro especializado en vulnerabilidades 0-day.", "Hacking"),
    DeepWebLink("Defcon Tor", "http://defcon.onion/", "Sitio oficial de la conferencia Defcon en Tor.", "Hacking")
)
