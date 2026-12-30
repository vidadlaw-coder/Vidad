package com.vidad.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF2D4E1D)
private val Gold = Color(0xFFD8B84E)
private val Page = Color(0xFFF7F8F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VidadApp() }
    }
}

@Composable
fun VidadApp() {
    var selected by remember { mutableStateOf("خانه") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Gold, background = Page)) {
        Scaffold(
            containerColor = Page,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("خانه", "قوانین", "مقالات", "بیشتر").forEach { label ->
                        val icon = when (label) {
                            "خانه" -> Icons.Default.Home
                            "قوانین" -> Icons.Default.Gavel
                            "مقالات" -> Icons.Default.Article
                            else -> Icons.Default.Menu
                        }
                        NavigationBarItem(
                            selected = selected == label || (label == "بیشتر" && selected in listOf("اخبار", "کتابخانه", "دوره‌ها")),
                            onClick = { selected = label },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header()
                when (selected) {
                    "خانه" -> HomeScreen { selected = it }
                    "قوانین" -> SectionScreen("بانک قوانین", "دسترسی موضوعی به قوانین و مقررات", listOf("قانون اساسی جمهوری اسلامی ایران", "قانون مدنی", "قانون تجارت", "قانون مجازات اسلامی", "قانون دیوان عدالت اداری"))
                    "مقالات" -> SectionScreen("مقالات و یادداشت‌ها", "تحلیل‌ها و پژوهش‌های حقوق عمومی", listOf("حاکمیت قانون و مهار قدرت عمومی", "حقوق شهروندی و اداره عمومی", "نظارت قضایی بر تصمیمات اداری"))
                    else -> SectionScreen("بخش‌های ویداد", "انتخاب بخش موردنظر", listOf("اخبار حقوق عمومی", "کتابخانه", "دوره‌های آموزشی"))
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth().background(Green).padding(horizontal = 20.dp, vertical = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.End) {
            Text("ویداد", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("پایگاه تخصصی حقوق عمومی", color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
        }
        Icon(Icons.Default.AccountBalance, contentDescription = "نشان ویداد", tint = Gold, modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun HomeScreen(onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                Text("به ویداد خوش آمدی", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Green)
                Text("دانش و تحلیل حقوق عمومی، در یکجا", color = Color.DarkGray, fontSize = 13.sp)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Green), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("دانش حقوقی، دسترسی ساده‌تر", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("قوانین، پژوهش‌ها و تحولات حقوق عمومی را دنبال کن.", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
                    TextButton(onClick = { onOpen("قوانین") }) { Text("ورود به بانک قوانین ←", color = Gold) }
                }
            }
        }
        item { Text("دسترسی سریع", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Green) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val entries = listOf(
                    Triple("بانک قوانین", "متن قوانین و مقررات", Icons.Default.Gavel),
                    Triple("مقالات و یادداشت‌ها", "پژوهش و تحلیل حقوقی", Icons.Default.Article),
                    Triple("اخبار حقوق عمومی", "آخرین تحولات حقوقی", Icons.Default.Newspaper),
                    Triple("کتابخانه", "منابع و آثار علمی", Icons.Default.LocalLibrary),
                    Triple("دوره‌های آموزشی", "یادگیری ساختارمند", Icons.Default.School)
                )
                entries.forEach { (title, subtitle, icon) ->
                    Card(modifier = Modifier.fillMaxWidth().clickable {
                        onOpen(when (title) { "بانک قوانین" -> "قوانین"; "مقالات و یادداشت‌ها" -> "مقالات"; else -> "بیشتر" })
                    }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Green)
                            Spacer(Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(title, fontWeight = FontWeight.SemiBold, color = Green)
                                Text(subtitle, fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(Modifier.width(12.dp))
                            Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.size(25.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionScreen(title: String, subtitle: String, entries: List<String>) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Green)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
        items(entries.size) { index ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Green)
                    Spacer(Modifier.weight(1f))
                    Text(entries[index], color = Color(0xFF263323), fontSize = 14.sp)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Default.Description, contentDescription = null, tint = Green)
                }
            }
        }
    }
}
