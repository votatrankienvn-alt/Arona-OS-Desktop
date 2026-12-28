plugins {
    kotlin("jvm")
    id("org.jetbrains.compose") version "1.10.0"
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation("com.squareup.okhttp3:okhttp:4.10.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.2")
    implementation("org.json:json:20240303")
    implementation("androidx.datastore:datastore-preferences-core:1.1.7")
    implementation("androidx.room:room-runtime:2.7.0")
    implementation("androidx.sqlite:sqlite-bundled:2.5.0")
}

compose.desktop {
    application {
        mainClass = "com.kienpapai.aronaos.desktop.MainKt"
        jvmArgs += listOf(
            "-XX:CompileCommand=exclude,androidx/compose/runtime/SlotReader,objectKey",
            "-Dskiko.renderApi=SOFTWARE",
            "-Djava.net.preferIPv4Stack=true"
        )
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.AppImage
            )
            packageName = "AronaOS"
            packageVersion = "1.0.0"
            modules("java.naming", "java.security.jgss", "jdk.crypto.ec", "jdk.crypto.cryptoki", "jdk.unsupported")
        }
    }
}
