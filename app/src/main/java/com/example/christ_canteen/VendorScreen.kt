package com.example.christ_canteen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@Composable
fun VendorScreen(viewModel: VendorViewModel, modifier: Modifier = Modifier) {
    val orders by viewModel.orders.collectAsState()
    var selectedTab by remember { mutableStateOf("New") }

    val filteredOrders = when (selectedTab) {
        "New" -> orders.filter { it.status == "PENDING" }
        "Preparing" -> orders.filter { it.status == "PREPARING" }
        "Ready" -> orders.filter { it.status == "READY" }
        else -> orders
    }

    val newCount = orders.count { it.status == "PENDING" }
    val preparingCount = orders.count { it.status == "PREPARING" }
    val readyCount = orders.count { it.status == "READY" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        VendorHeader()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TabItem("New ($newCount)", selectedTab == "New") { selectedTab = "New" }
            TabItem("Preparing ($preparingCount)", selectedTab == "Preparing") { selectedTab = "Preparing" }
            TabItem("Ready ($readyCount)", selectedTab == "Ready") { selectedTab = "Ready" }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SummaryCard(orders.size)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredOrders) { order ->
                ModernOrderCard(order, onStatusUpdate = { newStatus ->
                    viewModel.updateOrderStatus(order.id, newStatus)
                })
            }
        }
    }
}

@Composable
fun VendorHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFF57C00),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Home,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Mingos Dashboard", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Kitchen is Open", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        IconButton(onClick = { }) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Color.Black)
        }
    }
}

@Composable
fun TabItem(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(IntrinsicSize.Max).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onClick) {
            Text(
                text = label,
                color = if (isSelected) Color(0xFFF57C00) else Color.Gray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
        if (isSelected) {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFF57C00)))
        }
    }
}

@Composable
fun SummaryCard(count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFE0B2))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "ACTIVE ORDERS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF57C00))
                Text(text = String.format(Locale.getDefault(), "%02d", count), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF57C00))
            }
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF57C00), modifier = Modifier.size(56.dp)) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
fun ModernOrderCard(order: Order, onStatusUpdate: (String) -> Unit) {
    val timeAgo = getTimeAgo(order.timestamp)
    val isUrgent = order.predictedTime > 15 

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isUrgent) 2.dp else 0.dp,
                color = if (isUrgent) Color.Red else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row {
            if (isUrgent) {
                Box(modifier = Modifier.width(4.dp).height(100.dp).background(Color.Red))
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        text = if (isUrgent) "URGENT" else "NEW ORDER",
                        containerColor = if (isUrgent) Color(0xFFFFEBEE) else Color(0xFFE3F2FD),
                        contentColor = if (isUrgent) Color.Red else Color(0xFF1976D2)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "ORDERED", fontSize = 10.sp, color = Color.Gray)
                        Text(text = timeAgo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isUrgent) Color.Red else Color.Black)
                    }
                }

                Text(
                    text = "#${order.orderId.replace("ORD-", "")}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFFF9F9F9), RoundedCornerShape(8.dp)).padding(12.dp)
                ) {
                    OrderItemRow(order.itemName)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (order.status) {
                        "PENDING" -> {
                            ActionButton(
                                text = "Start Preparing",
                                icon = Icons.Default.PlayArrow,
                                containerColor = Color(0xFFF57C00),
                                contentColor = Color.White,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onStatusUpdate("PREPARING") }
                            )
                        }
                        "PREPARING" -> {
                            ActionButton(
                                text = "Mark Ready",
                                icon = Icons.Default.CheckCircle,
                                containerColor = Color(0xFF4CAF50),
                                contentColor = Color.White,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onStatusUpdate("READY") }
                            )
                        }
                        "READY" -> {
                            ActionButton(
                                text = "Mark Collected",
                                icon = Icons.Default.Check,
                                containerColor = Color(0xFF2196F3),
                                contentColor = Color.White,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onStatusUpdate("COLLECTED") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderItemRow(name: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(4.dp)) {
            Text(
                text = "1x",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57C00),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun Badge(text: String, containerColor: Color, contentColor: Color) {
    Surface(color = containerColor, shape = RoundedCornerShape(4.dp)) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    isOutlined: Boolean = false,
    onClick: () -> Unit
) {
    if (isOutlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, containerColor),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val mins = diff / (1000 * 60)
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "$mins mins ago"
        else -> "${mins / 60} hours ago"
    }
}
