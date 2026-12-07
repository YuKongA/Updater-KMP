plugins {
    id("updater.multiplatform")
}

kotlin {
    jvm("desktop")
    iosArm64()
    iosSimulatorArm64()
    macosArm64()

    wasmJs {
        browser()
    }
}
