package com.example.dolgozatmosoda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class ReceiptActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val customer = intent.getStringExtra("customer") ?: ""
        val weight = intent.getIntExtra("weight", 0)
        val startTime = intent.getLongExtra("startTime", 0L)
        val finishTime = intent.getLongExtra("finishTime", 0L)
        val fee = intent.getIntExtra("fee", 0)

        setContent {
            MaterialTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Mosodai bizonylat",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text("Ügyfél: $customer")
                    Text("Tömeg: $weight kg")
                    Text("Leadás: ${formatTime(startTime)}")
                    Text("Befejezés: ${formatTime(finishTime)}")
                    Text("Fizetendő: $fee Ft")

                    Button(
                        onClick = { finish() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) {
                        Text("Vissza a mosodához")
                    }
                }
            }
        }
    }
}
