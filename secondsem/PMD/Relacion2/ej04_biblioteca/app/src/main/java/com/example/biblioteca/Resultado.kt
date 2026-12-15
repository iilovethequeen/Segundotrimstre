package com.example.biblioteca

sealed class Resultado<out T> {
    data class Ok<T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
