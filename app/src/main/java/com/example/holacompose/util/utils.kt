package com.example.holacompose.util

fun limpiarNombre(original: String): String {
    return original
        .replace("\\[.*?]".toRegex(), "") // Quita [VIRTUAL] u otras etiquetas
        .replace("[^A-Za-z0-9 ]".toRegex(), "") // Quita símbolos especiales
        .replace("\\s+".toRegex(), " ") // Quita espacios extra
        .trim()
}
