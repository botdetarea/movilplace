rootProject.name = "movilplace"

// Incluimos la App de Android
include(":app")
project(":app").projectDir = file("movilplace-android/app")

// Incluimos el Backend de Ktor
include(":backend")
project(":backend").projectDir = file("movilplace-backend")
