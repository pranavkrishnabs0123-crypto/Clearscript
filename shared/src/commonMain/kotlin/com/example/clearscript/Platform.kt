package com.example.clearscript

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
