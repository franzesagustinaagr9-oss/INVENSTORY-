
package com.invenstory.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Product(
    val name: String,
    val quantity: Int,
    val cost: Double,
    val price: Double,
    val reorderLevel: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                InventoryApp()
            }
        }
    }
}

@Composable
fun InventoryApp() {

    var products by remember {
        mutableStateOf(
            listOf(
                Product("Coffee Beans", 25, 150.0, 220.0, 10),
                Product("Milk", 8, 80.0, 120.0, 10)
            )
        )
    }

    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var reorder by remember { mutableStateOf("5") }

    val totalUnits = products.sumOf { it.quantity }
    val inventoryValue = products.sumOf {
        it.quantity * it.cost
    }
    val lowStock = products.count {
        it.quantity <= it.reorderLevel
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true }
            ) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {

            item {
                Text(
                    "INVENSTORY!",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text("Smart Inventory Management")

                Spacer(Modifier.height(24.dp))

                DashboardCard(
                    "Total Inventory Value",
                    "₱${"%,.2f".format(inventoryValue)}"
                )

                DashboardCard(
                    "Total Units",
                    totalUnits.toString()
                )

                DashboardCard(
                    "Low Stock Items",
                    lowStock.toString()
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    "Inventory Records",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))
            }

            items(products) { product ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            product.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Quantity: ${product.quantity}")
                        Text("Unit Cost: ₱${product.cost}")
                        Text("Selling Price: ₱${product.price}")

                        Text(
                            if (product.quantity <= product.reorderLevel)
                                "LOW STOCK"
                            else
                                "IN STOCK",
                            color = if (
                                product.quantity <= product.reorderLevel
                            ) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add New Product") },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") }
                    )

                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") }
                    )

                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Unit Cost (₱)") }
                    )

                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Selling Price (₱)") }
                    )

                    OutlinedTextField(
                        value = reorder,
                        onValueChange = { reorder = it },
                        label = { Text("Low Stock Level") }
                    )
                }
            },

            confirmButton = {
                Button(
                    onClick = {

                        val q = quantity.toIntOrNull()
                        val c = cost.toDoubleOrNull()
                        val p = price.toDoubleOrNull()
                        val r = reorder.toIntOrNull()

                        if (
                            name.isNotBlank() &&
                            q != null && q >= 0 &&
                            c != null && c >= 0 &&
                            p != null && p >= 0 &&
                            r != null && r >= 0
                        ) {

                            products = products + Product(
                                name.trim(), q, c, p, r
                            )

                            name = ""
                            quantity = ""
                            cost = ""
                            price = ""
                            reorder = "5"

                            showDialog = false
                        }
                    }
                ) {
                    Text("Save Product")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(title)
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
