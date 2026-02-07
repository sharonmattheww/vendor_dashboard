package com.example.christ_canteen

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar

data class Order(
    val id: String = "",
    val itemName: String = "",
    val orderId: String = "",
    val outletName: String = "",
    val predictedReadyTime: String = "",
    val predictedTime: Int = 0,
    val price: Int = 0,
    val status: String = "PENDING",
    val studentName: String = "",
    val timestamp: Long = 0L
)

class VendorViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val ordersCollection = db.collection("orders")
    
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    init {
        listenForOrders()
    }

    private fun listenForOrders() {
        ordersCollection
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("VendorVM", "Firestore Error: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val orderList = mutableListOf<Order>()
                    for (doc in snapshot.documents) {
                        try {
                            val rawTimestamp = doc.get("timestamp")
                            val tsLong = when (rawTimestamp) {
                                is Long -> rawTimestamp
                                is Timestamp -> rawTimestamp.toDate().time
                                else -> 0L
                            }

                            val order = Order(
                                id = doc.id,
                                itemName = doc.getString("itemName") ?: "",
                                orderId = doc.getString("orderId") ?: "",
                                outletName = doc.getString("outletName") ?: "",
                                predictedReadyTime = doc.getString("predictedReadyTime") ?: "",
                                predictedTime = doc.getLong("predictedTime")?.toInt() ?: 0,
                                price = doc.getLong("price")?.toInt() ?: 0,
                                status = doc.getString("status") ?: "PENDING",
                                studentName = doc.getString("studentName") ?: "Unknown",
                                timestamp = tsLong
                            )
                            orderList.add(order)
                        } catch (e: Exception) {
                            Log.e("VendorVM", "Error parsing doc ${doc.id}: ${e.message}")
                        }
                    }
                    
                    // Show active orders
                    _orders.value = orderList.filter { it.status != "COLLECTED" }
                    
                    // Trigger AI prediction calculation for PENDING/PREPARING orders
                    calculatePredictions(orderList.filter { it.status == "PENDING" || it.status == "PREPARING" })
                }
            }
    }

    private fun calculatePredictions(activeOrders: List<Order>) {
        var cumulativeMinutes = 0
        activeOrders.forEach { order ->
            // Assume each order takes at least 5 mins or its own predictedTime if available
            val prepDuration = if (order.predictedTime > 0) order.predictedTime else 5
            cumulativeMinutes += prepDuration
            
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.MINUTE, cumulativeMinutes)
            val newPredictedReadyTime = String.format("%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
            
            if (order.predictedReadyTime != newPredictedReadyTime) {
                ordersCollection.document(order.id).update("predictedReadyTime", newPredictedReadyTime)
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        ordersCollection.document(orderId).update("status", newStatus)
    }
}
