package com.example

import android.app.Activity
import android.os.Bundle

class HealthConnectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This activity handles the Health Connect permission rationale.
        // It can just be an empty activity that closes itself after handling intent.
        finish()
    }
}
