package com.ryangr0.fintechstarter.client

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.ryangr0.fintechstarter.client.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Fintech Starter Client",
    ) {
        App()
    }
}
