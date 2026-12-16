package com.example.dolgozatmosoda

import Laundry
import LaundryDatabaseHelper
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                LaundryScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaundryScreen() {
    val context = LocalContext.current

    val db = remember {
        LaundryDatabaseHelper(context.applicationContext)
    }

    val preferences = remember {
        context.getSharedPreferences(
            "mosoda_beallitasok",
            Context.MODE_PRIVATE
        )
    }

    var price by remember {
        mutableStateOf(preferences.getInt("kg_ar", 800))
    }

    var customer by remember {
        mutableStateOf("")
    }

    var weightInput by remember {
        mutableStateOf("")
    }

    var activeLaundry by remember {
        mutableStateOf(db.getActiveLaundry())
    }

    var history by remember {
        mutableStateOf(db.getHistory())
    }

    var selectedView by remember {
        mutableStateOf(0)
    }

    var priceInput by remember {
        mutableStateOf(price.toString())
    }

    var customerError by remember {
        mutableStateOf(false)
    }

    var weightError by remember {
        mutableStateOf(false)
    }

    var priceError by remember {
        mutableStateOf(false)
    }

    fun refresh() {
        activeLaundry = db.getActiveLaundry()
        history = db.getHistory()
    }

    fun startLaundry() {
        val parsedWeight = weightInput.trim().toIntOrNull()

        customerError = customer.isBlank()
        weightError = parsedWeight == null || parsedWeight <= 0

        if (customerError || weightError) {
            Toast.makeText(
                context,
                "Adj meg érvényes adatokat!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        db.addLaundry(
            customer.trim(),
            parsedWeight!!,
            System.currentTimeMillis()
        )

        customer = ""
        weightInput = ""
        customerError = false
        weightError = false

        refresh()

        Toast.makeText(
            context,
            "Mosás elindítva!",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun finishLaundry(laundry: Laundry) {
        val finishTime = System.currentTimeMillis()
        val calculatedFee = laundry.weight.toLong() * price.toLong()

        if (calculatedFee > Int.MAX_VALUE) {
            Toast.makeText(
                context,
                "A fizetendő összeg túl nagy!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val fee = calculatedFee.toInt()

        db.finishLaundry(
            laundry.id,
            finishTime,
            fee
        )

        refresh()

        val intent = Intent(
            context,
            ReceiptActivity::class.java
        ).apply {
            putExtra("customer", laundry.customer)
            putExtra("weight", laundry.weight)
            putExtra("startTime", laundry.startTime)
            putExtra("finishTime", finishTime)
            putExtra("fee", fee)
        }

        context.startActivity(intent)
    }

    fun savePrice() {
        val newPrice = priceInput.trim().toIntOrNull()

        if (newPrice == null || newPrice <= 0) {
            priceError = true
            return
        }

        price = newPrice
        priceInput = newPrice.toString()
        priceError = false

        preferences.edit()
            .putInt("kg_ar", newPrice)
            .apply()

        Toast.makeText(
            context,
            "Díj sikeresen módosítva!",
            Toast.LENGTH_SHORT
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Önkiszolgáló mosoda",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Folyamatban lévő mosások: ${activeLaundry.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = "Aktuális díj: $price Ft/kg")

        TabRow(selectedTabIndex = selectedView) {
            Tab(
                selected = selectedView == 0,
                onClick = { selectedView = 0 },
                text = { Text("Mosások") }
            )

            Tab(
                selected = selectedView == 1,
                onClick = { selectedView = 1 },
                text = { Text("Előzmények") }
            )

            Tab(
                selected = selectedView == 2,
                onClick = { selectedView = 2 },
                text = { Text("Beállítás") }
            )
        }

        when (selectedView) {
            0 -> {
                OutlinedTextField(
                    value = customer,
                    onValueChange = {
                        customer = it
                        customerError = false
                    },
                    label = { Text("Ügyfél neve") },
                    isError = customerError,
                    supportingText = {
                        if (customerError) {
                            Text("A név megadása kötelező.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        weightError = false
                    },
                    label = { Text("Ruhák tömege (kg)") },
                    isError = weightError,
                    supportingText = {
                        if (weightError) {
                            Text("Pozitív egész számot adj meg.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = { startLaundry() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mosás indítása")
                }

                HorizontalDivider()

                if (activeLaundry.isEmpty()) {
                    Text("Nincsenek folyamatban lévő mosások.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = activeLaundry,
                            key = { it.id }
                        ) { laundry ->
                            ActiveLaundryCard(
                                laundry = laundry,
                                onFinish = {
                                    finishLaundry(laundry)
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                if (history.isEmpty()) {
                    Text("Még nincsenek befejezett mosások.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = history,
                            key = { it.id }
                        ) { laundry ->
                            HistoryLaundryCard(laundry)
                        }
                    }
                }
            }

            2 -> {
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = {
                        priceInput = it
                        priceError = false
                    },
                    label = { Text("Kilogrammonkénti díj (Ft)") },
                    isError = priceError,
                    supportingText = {
                        if (priceError) {
                            Text("Pozitív egész számot adj meg.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = { savePrice() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mentés")
                }

                Text(
                    text = "Az új díj a következő mosás befejezésekor lesz érvényes."
                )
            }
        }
    }
}

@Composable
fun ActiveLaundryCard(
    laundry: Laundry,
    onFinish: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = laundry.customer,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Tömeg: ${laundry.weight} kg")
            Text("Leadás: ${formatTime(laundry.startTime)}")

            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mosás befejezése")
            }
        }
    }
}

@Composable
fun HistoryLaundryCard(laundry: Laundry) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = laundry.customer,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Tömeg: ${laundry.weight} kg")
            Text("Leadás: ${formatTime(laundry.startTime)}")
            Text("Befejezés: ${formatTime(laundry.finishTime ?: 0L)}")
            Text("Fizetve: ${laundry.fee ?: 0} Ft")
        }
    }
}

fun formatTime(millis: Long): String {
    val formatter = SimpleDateFormat(
        "HH:mm",
        Locale.getDefault()
    )

    return formatter.format(Date(millis))
}
