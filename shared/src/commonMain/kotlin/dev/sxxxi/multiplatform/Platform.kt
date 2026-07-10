package dev.sxxxi.multiplatform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform