package com.queueless.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0B1424)
private val Panel = Color(0xFF142338)
private val Panel2 = Color(0xFF1B3048)
private val Teal = Color(0xFF19C6AE)
private val Mint = Color(0xFFB9F5E9)
private val Muted = Color(0xFF9DB0C4)
private val White = Color(0xFFF4F8FC)

data class Ticket(val number: Int, val name: String, val service: String, var status: String = "Waiting")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(11, 20, 36)
        window.navigationBarColor = android.graphics.Color.rgb(11, 20, 36)
        setContent { QueueLessApp() }
    }
}

@Composable
fun QueueLessApp() {
    var mode by remember { mutableStateOf("Customer") }
    var business by remember { mutableStateOf("Glow Salon") }
    var nextNumber by remember { mutableIntStateOf(18) }
    var myTicket by remember { mutableStateOf<Ticket?>(null) }
    val tickets = remember {
        mutableStateListOf(
            Ticket(14, "Aarav", "Haircut", "Serving"),
            Ticket(15, "Riya", "Haircut"),
            Ticket(16, "Kabir", "Haircut"),
            Ticket(17, "Meera", "Haircut")
        )
    }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Teal, background = Navy, surface = Panel,
        onPrimary = Navy, onBackground = White, onSurface = White
    )) {
        Column(Modifier.fillMaxSize().background(Navy)) {
            Header()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)
                    .background(Panel, RoundedCornerShape(14.dp)).padding(4.dp)
            ) {
                ModeButton("Customer", mode == "Customer", Modifier.weight(1f)) { mode = "Customer" }
                ModeButton("Business", mode == "Business", Modifier.weight(1f)) { mode = "Business" }
            }
            if (mode == "Customer") {
                CustomerScreen(
                    business = business,
                    onBusiness = { business = it },
                    ticket = myTicket,
                    queue = tickets,
                    onJoin = {
                        if (myTicket == null || myTicket?.status == "Completed") {
                            val t = Ticket(nextNumber, "You", "General service")
                            nextNumber++
                            tickets.add(t)
                            myTicket = t
                        }
                    },
                    onCancel = {
                        myTicket?.let { t -> tickets.removeAll { it.number == t.number } }
                        myTicket = null
                    }
                )
            } else {
                BusinessScreen(tickets, onNext = {
                    val serving = tickets.firstOrNull { it.status == "Serving" }
                    if (serving != null) serving.status = "Completed"
                    val next = tickets.firstOrNull { it.status == "Waiting" }
                    if (next != null) next.status = "Serving"
                }, onComplete = {
                    tickets.firstOrNull { it.status == "Serving" }?.status = "Completed"
                })
            }
        }
    }
}

@Composable
fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(Teal, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text("Q", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("QueueLess", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Skip the line. Keep your time.", color = Muted, fontSize = 10.sp)
            }
        }
        Text("● DEMO", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.border(1.dp, Teal.copy(alpha = .5f), CircleShape).padding(horizontal = 10.dp, vertical = 7.dp))
    }
}

@Composable
fun ModeButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(42.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Teal else Color.Transparent,
            contentColor = if (selected) Navy else Muted
        ), shape = RoundedCornerShape(11.dp), contentPadding = PaddingValues(4.dp)) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun CustomerScreen(
    business: String,
    onBusiness: (String) -> Unit,
    ticket: Ticket?,
    queue: List<Ticket>,
    onJoin: () -> Unit,
    onCancel: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text("YOUR TIME MATTERS", color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Join a queue.\nNot a crowd.", color = White, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold)
        Text("Choose a place and take your spot from anywhere nearby.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(17.dp))
        CardBlock {
            Text("SELECT A BUSINESS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            listOf("Glow Salon", "CityCare Clinic", "Brew & Bean Café").forEach { name ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(when(name) {
                            "Glow Salon" -> "Haircuts • 4 people in queue"
                            "CityCare Clinic" -> "General consultation • 6 people"
                            else -> "Table service • 2 groups waiting"
                        }, color = Muted, fontSize = 11.sp)
                    }
                    RadioButton(selected = business == name, onClick = { onBusiness(name) }, colors = RadioButtonDefaults.colors(selectedColor = Teal))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (ticket == null) {
            CardBlock {
                Text("READY WHEN YOU ARE", color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Get your virtual token", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Join the demo queue for $business. Your token and estimated wait will appear here.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onJoin, modifier = Modifier.fillMaxWidth().height(49.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Navy),
                    shape = RoundedCornerShape(13.dp)) {
                    Text("＋  JOIN QUEUE", fontWeight = FontWeight.Black, letterSpacing = .7.sp)
                }
            }
        } else {
            CardBlock {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("YOUR LIVE TOKEN", color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("● ACTIVE", color = Mint, fontSize = 10.sp)
                }
                Text("A${ticket.number}", color = White, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold)
                Text(business, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                val ahead = queue.count { it.number < ticket.number && it.status != "Completed" }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat("PEOPLE AHEAD", ahead.toString())
                    Stat("EST. WAIT", "${ahead * 5} min")
                    Stat("STATUS", ticket.status)
                }
                Spacer(Modifier.height(14.dp))
                Text(if(ticket.status == "Serving") "It's almost your turn. Please head to the counter." else "You're all set. You can wait somewhere comfortable.", color = Mint, fontSize = 12.sp)
                OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Muted)) {
                    Text("Leave queue")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("HOW IT WORKS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("01  Choose a business     02  Join     03  Track     04  Get served", color = White, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
    }
}

@Composable
fun BusinessScreen(tickets: List<Ticket>, onNext: () -> Unit, onComplete: () -> Unit) {
    val waiting = tickets.count { it.status == "Waiting" }
    val serving = tickets.firstOrNull { it.status == "Serving" }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text("BUSINESS CONTROL CENTRE", color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Queue dashboard", color = White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text("Manage walk-ins without the crowd.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricCard("WAITING", waiting.toString(), Modifier.weight(1f))
            MetricCard("NOW SERVING", serving?.let { "A${it.number}" } ?: "—", Modifier.weight(1f))
            MetricCard("COMPLETED", tickets.count { it.status == "Completed" }.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        CardBlock {
            Text("CURRENT SERVICE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(serving?.let { "Token A${it.number}" } ?: "No customer being served", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(serving?.name ?: "Call the next customer when ready.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Navy)) {
                Text("CALL NEXT TOKEN  →", fontWeight = FontWeight.Black)
            }
            OutlinedButton(onClick = onComplete, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint)) {
                Text("Mark current as completed")
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("QUEUE ACTIVITY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(tickets.sortedBy { it.number }) { t ->
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("A${t.number}", color = Teal, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, modifier = Modifier.width(62.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(t.service, color = Muted, fontSize = 10.sp)
                    }
                    Text(t.status.uppercase(), color = when(t.status) { "Serving" -> Mint; "Completed" -> Muted; else -> White }, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).border(1.dp, Panel2, RoundedCornerShape(18.dp)).padding(15.dp), content = content)
}
@Composable
fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
fun MetricCard(label: String, value: String, modifier: Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(14.dp)).padding(11.dp)) {
        Text(label, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Teal, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
    }
}
