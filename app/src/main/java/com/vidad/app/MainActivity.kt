package com.vidad.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF2D4E1D)
private val ForestDark = Color(0xFF203916)
private val Gold = Color(0xFFD8B84E)
private val Canvas = Color(0xFFF5F7F2)
private val Ink = Color(0xFF1E281B)
private val Muted = Color(0xFF788174)
private val Line = Color(0xFFE7EBE3)

private data class Law(val title: String, val category: String, val description: String, val tag: String)

private val lawCategories = listOf(
    "همه", "قوانین اساسی", "حقوق عمومی", "حقوق مدنی", "حقوق کیفری",
    "تجارت", "کار و تأمین اجتماعی", "مالیاتی"
)

private val laws = listOf(
    Law("قانون اساسی جمهوری اسلامی ایران", "قوانین اساسی", "اصول بنیادین ساختار حکومت و حقوق ملت", "۱۷۷ اصل"),
    Law("قانون مدنی", "حقوق مدنی", "اشخاص، اموال، قراردادها و مسئولیت مدنی", "۱۳۳۵ ماده"),
    Law("قانون تجارت", "تجارت", "تجار، شرکت‌های تجاری، اسناد و ورشکستگی", "۶۰۰ ماده"),
    Law("قانون مجازات اسلامی", "حقوق کیفری", "کلیات، حدود، قصاص، دیات و تعزیرات", "مصوب ۱۳۹۲"),
    Law("قانون آیین دادرسی مدنی", "حقوق مدنی", "اصول و تشریفات رسیدگی به دعاوی حقوقی", "مصوب ۱۳۷۹"),
    Law("قانون آیین دادرسی کیفری", "حقوق کیفری", "اصول و تشریفات تعقیب و رسیدگی کیفری", "مصوب ۱۳۹۲"),
    Law("قانون دیوان عدالت اداری", "حقوق عمومی", "صلاحیت و تشکیلات مرجع نظارت قضایی اداری", "اصلاحی ۱۴۰۲"),
    Law("قانون مدیریت خدمات کشوری", "حقوق عمومی", "نظام اداری و حقوق و تکالیف کارکنان دولت", "مصوب ۱۳۸۶"),
    Law("قانون رسیدگی به تخلفات اداری", "حقوق عمومی", "تخلفات و ضمانت‌اجراهای انتظامی کارکنان", "مصوب ۱۳۷۲"),
    Law("قانون کار", "کار و تأمین اجتماعی", "روابط کارگر و کارفرما و شرایط کار", "مصوب ۱۳۶۹"),
    Law("قانون تأمین اجتماعی", "کار و تأمین اجتماعی", "بیمه‌ها، تعهدات و حمایت‌های تأمین اجتماعی", "مصوب ۱۳۵۴"),
    Law("قانون مالیات‌های مستقیم", "مالیاتی", "احکام مالیات بر درآمد و دارایی", "اصلاحی ۱۳۹۴"),
    Law("قانون مالیات بر ارزش افزوده", "مالیاتی", "مقررات مالیات و عوارض ارزش افزوده", "مصوب ۱۴۰۰"),
    Law("قانون انتشار و دسترسی آزاد به اطلاعات", "حقوق عمومی", "حق دسترسی شهروندان به اطلاعات عمومی", "مصوب ۱۳۸۸"),
    Law("قانون ارتقای سلامت نظام اداری و مقابله با فساد", "حقوق عمومی", "شفافیت، پیشگیری و مقابله با فساد اداری", "مصوب ۱۳۹۰"),
    Law("قانون تجارت الکترونیکی", "تجارت", "مبادلات الکترونیکی، داده‌پیام و امضای الکترونیکی", "مصوب ۱۳۸۲")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(32, 57, 22)
        window.navigationBarColor = android.graphics.Color.rgb(245, 247, 242)
        setContent { VidadApp() }
    }
}

@Composable
fun VidadApp() {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("همه") }
    var selectedLaw by remember { mutableStateOf<Law?>(null) }
    var saved by remember { mutableStateOf(setOf<String>()) }

    val visible = laws.filter {
        (category == "همه" || it.category == category) &&
        (query.isBlank() || it.title.contains(query.trim(), true) ||
            it.description.contains(query.trim(), true) || it.category.contains(query.trim(), true))
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Forest, onPrimary = Color.White, secondary = Gold,
        background = Canvas, surface = Color.White, onSurface = Ink
    )) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = Canvas) {
                if (selectedLaw == null) {
                    Column(Modifier.fillMaxSize()) {
                        TopHeader()
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(17.dp)
                        ) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("بانک قوانین و مقررات", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                                    Text("متن قانون، دسته‌بندی‌شده و همیشه در دسترس", fontSize = 13.sp, color = Muted)
                                }
                            }
                            item { SearchBox(query) { query = it } }
                            item {
                                Row(
                                    Modifier.fillMaxWidth().background(Forest, RoundedCornerShape(20.dp)).padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("قانون را سریع‌تر پیدا کن", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                        Text("جست‌وجو در عنوان و موضوع قوانین", color = Color.White.copy(alpha = .78f), fontSize = 11.sp)
                                    }
                                    Box(Modifier.size(48.dp).background(Color.White.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Gavel, null, tint = Gold, modifier = Modifier.size(25.dp))
                                    }
                                }
                            }
                            item { SectionHeading("دسته‌بندی موضوعی", "انتخاب حوزه حقوقی") }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        lawCategories.take(4).forEach { CategoryChip(it, category == it) { category = it } }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        lawCategories.drop(4).forEach { CategoryChip(it, category == it) { category = it } }
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${visible.size} عنوان", color = Muted, fontSize = 11.sp)
                                    Spacer(Modifier.weight(1f))
                                    Text("فهرست قوانین", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (visible.isEmpty()) {
                                item { EmptyState() }
                            } else {
                                items(visible) { law ->
                                    LawCard(law, law.title in saved, onOpen = { selectedLaw = law }, onSave = {
                                        saved = if (law.title in saved) saved - law.title else saved + law.title
                                    })
                                }
                            }
                        }
                    }
                } else {
                    LawDetail(selectedLaw!!, selectedLaw!!.title in saved,
                        onBack = { selectedLaw = null },
                        onSave = {
                            val title = selectedLaw!!.title
                            saved = if (title in saved) saved - title else saved + title
                        })
                }
            }
        }
    }
}

@Composable
private fun TopHeader() {
    Row(
        Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 20.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("ویداد", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Text("دانش حقوقی، دسترسی روشن", color = Color.White.copy(alpha = .72f), fontSize = 10.sp)
        }
        Box(Modifier.size(42.dp).background(Color.White.copy(alpha = .10f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.AccountBalance, contentDescription = "نشان ویداد", tint = Gold, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("نام قانون یا موضوع موردنظر...", fontSize = 12.sp, color = Muted) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Forest) },
        trailingIcon = if (value.isNotEmpty()) ({ IconButton(onClick = { onChange("") }) { Icon(Icons.Default.Close, "پاک کردن") } }) else null,
        singleLine = true, shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Forest, unfocusedBorderColor = Line,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
        )
    )
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(subtitle, fontSize = 11.sp, color = Muted)
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Forest else Color.White,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Line),
        modifier = Modifier.height(38.dp)
    ) {
        Box(Modifier.padding(horizontal = 11.dp), contentAlignment = Alignment.Center) {
            Text(label, color = if (selected) Color.White else Ink, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
}

@Composable
private fun LawCard(law: Law, isSaved: Boolean, onOpen: () -> Unit, onSave: () -> Unit) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSave, modifier = Modifier.size(34.dp)) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "نشان‌کردن قانون", tint = if (isSaved) Forest else Muted, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(law.title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                Text(law.description, color = Muted, fontSize = 10.sp, textAlign = TextAlign.End)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(law.tag, color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    Box(Modifier.size(3.dp).background(Gold, CircleShape))
                    Text(law.category, color = Muted, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(42.dp).background(Color(0xFFF0F4EC), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Description, null, tint = Forest, modifier = Modifier.size(21.dp))
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.SearchOff, null, tint = Muted, modifier = Modifier.size(34.dp))
        Text("موردی پیدا نشد", color = Ink, fontWeight = FontWeight.SemiBold)
        Text("عبارت جست‌وجو یا دسته‌بندی را تغییر بده.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LawDetail(law: Law, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text("مشخصات قانون", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.End) {
            Box(Modifier.size(54.dp).background(Color(0xFFEAF0E5), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Gavel, null, tint = Forest, modifier = Modifier.size(27.dp))
            }
            Text(law.title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            Text(law.description, color = Muted, fontSize = 13.sp, textAlign = TextAlign.End)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(law.tag, fontSize = 10.sp) })
                AssistChip(onClick = {}, label = { Text(law.category, fontSize = 10.sp) })
            }
            HorizontalDivider(color = Line)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("وضعیت متن قانون", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("این نسخه، فهرست و دسته‌بندی قوانین را در اختیار می‌گذارد. متن کامل و تنقیح‌شده این قانون هنوز به بانک داده اپ اضافه نشده و برای جلوگیری از نمایش متن ناقص یا نادرست، در این صفحه درج نشده است.", color = Muted, fontSize = 12.sp, lineHeight = 21.sp, textAlign = TextAlign.End)
                }
            }
            OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isSaved) "حذف از نشان‌شده‌ها" else "نشان‌کردن قانون")
            }
        }
    }
}
