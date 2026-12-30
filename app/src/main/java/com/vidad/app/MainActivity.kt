package com.vidad.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF2D4E1D)
private val ForestDark = Color(0xFF203916)
private val Gold = Color(0xFFD8B84E)
private val Canvas = Color(0xFFF1F4ED)
private val Ink = Color(0xFF1E281B)
private val Muted = Color(0xFF788174)
private val Line = Color(0xFFE2E8DC)
private val PersianSerif = FontFamily.Serif

private data class Law(val title: String, val category: String, val description: String, val tag: String)
private data class LawCategory(val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val lawCategories = listOf(
    LawCategory("حقوقی", "مدنی، قراردادها و مسئولیت", Icons.Default.Balance),
    LawCategory("کیفری", "جرایم، مجازات‌ها و دادرسی", Icons.Default.Gavel),
    LawCategory("تجارت", "شرکت‌ها و اسناد تجاری", Icons.Default.BusinessCenter),
    LawCategory("حقوق اساسی", "قانون اساسی و حقوق ملت", Icons.Default.AccountBalance),
    LawCategory("حقوق عمومی", "حکمرانی و نهادهای عمومی", Icons.Default.AccountBalance),
    LawCategory("حقوق اداری", "تصمیمات و تخلفات اداری", Icons.Default.Domain),
    LawCategory("خانواده", "ازدواج، طلاق و امور حسبی", Icons.Default.FamilyRestroom),
    LawCategory("کار و تأمین اجتماعی", "روابط کار و بیمه", Icons.Default.Work),
    LawCategory("مالیاتی", "مالیات‌ها و عوارض", Icons.Default.ReceiptLong),
    LawCategory("آیین دادرسی", "اصول و تشریفات رسیدگی", Icons.Default.Policy),
    LawCategory("ثبت و املاک", "اسناد رسمی و مالکیت", Icons.Default.HomeWork),
    LawCategory("مالکیت فکری", "اختراع، علامت و آثار", Icons.Default.Lightbulb)
)

private val laws = listOf(
    Law("قانون اساسی جمهوری اسلامی ایران", "حقوق اساسی", "اصول بنیادین ساختار حکومت و حقوق ملت", "۱۷۷ اصل"),
    Law("قانون مدنی", "حقوقی", "اشخاص، اموال، قراردادها و مسئولیت مدنی", "۱۳۳۵ ماده"),
    Law("قانون تجارت", "تجارت", "تجار، شرکت‌های تجاری، اسناد و ورشکستگی", "۶۰۰ ماده"),
    Law("قانون مجازات اسلامی", "کیفری", "کلیات، حدود، قصاص، دیات و تعزیرات", "مصوب ۱۳۹۲"),
    Law("قانون آیین دادرسی مدنی", "آیین دادرسی", "اصول و تشریفات رسیدگی به دعاوی حقوقی", "مصوب ۱۳۷۹"),
    Law("قانون آیین دادرسی کیفری", "آیین دادرسی", "اصول و تشریفات تعقیب و رسیدگی کیفری", "مصوب ۱۳۹۲"),
    Law("قانون دیوان عدالت اداری", "حقوق اداری", "صلاحیت و تشکیلات مرجع نظارت قضایی اداری", "اصلاحی ۱۴۰۲"),
    Law("قانون مدیریت خدمات کشوری", "حقوق اداری", "نظام اداری و حقوق و تکالیف کارکنان دولت", "مصوب ۱۳۸۶"),
    Law("قانون رسیدگی به تخلفات اداری", "حقوق اداری", "تخلفات و ضمانت‌اجراهای انتظامی کارکنان", "مصوب ۱۳۷۲"),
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
        window.navigationBarColor = android.graphics.Color.rgb(241, 244, 237)
        setContent { VidadApp() }
    }
}

@Composable
fun VidadApp() {
    var screen by remember { mutableStateOf("home") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var selectedLaw by remember { mutableStateOf<Law?>(null) }
    var saved by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Forest, onPrimary = Color.White, secondary = Gold,
        background = Canvas, surface = Color.White, onSurface = Ink
    )) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = PersianSerif)
        ) {
            Surface(Modifier.fillMaxSize(), color = Canvas) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when {
                            selectedLaw != null -> LawDetail(
                                selectedLaw!!, selectedLaw!!.title in saved,
                                onBack = { selectedLaw = null },
                                onSave = {
                                    val title = selectedLaw!!.title
                                    saved = if (title in saved) saved - title else saved + title
                                }
                            )
                            screen == "home" -> HomeScreen(
                                savedCount = saved.size,
                                onBank = { screen = "bank"; category = null; query = "" },
                                onSaved = { screen = "saved" },
                                onModule = { screen = it }
                            )
                            screen == "bank" || screen == "saved" -> BankScreen(
                                query = query,
                                onQuery = { query = it },
                                category = category,
                                onCategory = { category = it },
                                showSavedOnly = screen == "saved",
                                saved = saved,
                                onSave = { law -> saved = if (law.title in saved) saved - law.title else saved + law.title },
                                onOpen = { selectedLaw = it },
                                onBack = { screen = "home"; category = null; query = "" }
                            )
                            else -> ModuleScreen(
                                screen = screen,
                                onBack = { screen = "home" }
                            )
                        }
                    }
                    if (selectedLaw == null) MainNavigationBar(
                        current = screen,
                        onSelect = { screen = it; category = null; query = "" }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainNavigationBar(current: String, onSelect: (String) -> Unit) {
    val items = listOf(
        Triple("home", "خانه", Icons.Default.Home),
        Triple("bank", "قوانین", Icons.Default.MenuBook),
        Triple("notes", "جزوات", Icons.Default.Description),
        Triple("library", "کتابخانه", Icons.Default.LocalLibrary)
    )
    NavigationBar(containerColor = Color(0xFFFAFBF8), tonalElevation = 4.dp) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = current == route || (current == "saved" && route == "bank"),
                onClick = { onSelect(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Forest,
                    selectedTextColor = Forest,
                    indicatorColor = Color(0xFFE7EDE1),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}

@Composable
private fun ModuleScreen(screen: String, onBack: () -> Unit) {
    val title = when (screen) {
        "notes" -> "جزوات"
        "library" -> "کتابخانه"
        "precedents" -> "آراء وحدت رویه"
        "opinions" -> "نظریات مشورتی"
        "sessions" -> "نشست‌های قضایی"
        "terminology" -> "ترمینولوژی حقوقی"
        "calculators" -> "محاسبات حقوقی"
        "lawyer" -> "دستیار وکیل"
        else -> "بخش‌های ویداد"
    }
    val description = when (screen) {
        "notes" -> "جزوات آموزشی و درسی، مستقل از کتاب‌ها و منابع کتابخانه"
        "library" -> "کتاب‌ها، مقاله‌ها و منابع پژوهشی حقوقی"
        "precedents" -> "آرای وحدت رویه دیوان عالی کشور"
        "opinions" -> "نظریات مشورتی مراجع حقوقی"
        "sessions" -> "نشست‌ها و دیدگاه‌های قضایی"
        "terminology" -> "واژه‌نامه و اصطلاحات تخصصی حقوق"
        "calculators" -> "ابزارهای محاسباتی و کاربردی حقوقی"
        "lawyer" -> "فضای مدیریت امور و یادداشت‌های حقوقی"
        else -> "دسترسی به امکانات تخصصی ویداد"
    }
    val sections = when (screen) {
        "notes" -> listOf("جزوات درسی", "جزوات آزمونی", "جزوات آموزشی", "جزوات طبقه‌بندی‌شده")
        "library" -> listOf("کتاب‌های حقوقی", "مقاله‌های علمی", "پایان‌نامه‌ها و پژوهش‌ها", "منابع و مراجع")
        "precedents" -> listOf("جست‌وجو در آراء", "دسته‌بندی بر اساس مرجع", "آرای نشان‌شده")
        "opinions" -> listOf("جست‌وجوی نظریات", "دسته‌بندی موضوعی", "نظریات منتخب")
        "sessions" -> listOf("جست‌وجوی نشست‌ها", "دسته‌بندی موضوعی", "نشست‌های منتخب")
        "terminology" -> listOf("جست‌وجوی اصطلاح", "موضوعات تخصصی", "واژگان نشان‌شده")
        "calculators" -> listOf("محاسبه مهریه", "محاسبه دیه", "محاسبه ارث", "خسارت تأخیر تأدیه")
        "lawyer" -> listOf("یادداشت‌ها", "یادآورها", "پرونده‌ها", "موارد ذخیره‌شده")
        else -> emptyList()
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("ویداد | فضای اختصاصی این بخش", color = Color.White.copy(alpha = .7f), fontSize = 10.sp)
            }
            Icon(Icons.Default.FolderOpen, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(24.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().background(Forest, RoundedCornerShape(22.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(description, color = Color.White.copy(alpha = .8f), fontSize = 11.sp, textAlign = TextAlign.End)
                }
            }
            if (sections.isNotEmpty()) {
                item { SectionHeading("دسته‌بندی‌ها", "ساختار محتوایی این بخش") }
                items(sections) { section ->
                    Card(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF7)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChevronLeft, null, tint = Muted)
                            Spacer(Modifier.weight(1f))
                            Text(section, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.Default.Folder, null, tint = Forest)
                        }
                    }
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Default.Inventory2, null, tint = Muted, modifier = Modifier.size(30.dp))
                    Text("ساختار این بخش آماده‌سازی شده است", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("در این مرحله فقط بدنه و مسیرهای دسترسی طراحی می‌شوند؛ محتوا بعداً اضافه خواهد شد.", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    savedCount: Int,
    onBank: () -> Unit,
    onSaved: () -> Unit,
    onModule: (String) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        TopHeader()
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("به ویداد خوش آمدی", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("فضای یکپارچه مطالعه، پژوهش و دسترسی حقوقی", fontSize = 11.sp, color = Muted)
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().background(Forest, RoundedCornerShape(24.dp)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("دانش حقوقی،\nهمراه تو", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                            Text("قوانین، جزوات و منابع پژوهشی در یک محیط منظم", color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
                        }
                        Box(Modifier.size(58.dp).background(Color.White.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AccountBalance, null, tint = Gold, modifier = Modifier.size(32.dp))
                        }
                    }
                    Button(
                        onClick = onBank,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4F6F0), contentColor = Forest)
                    ) {
                        Text("ورود به بانک قوانین", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.width(7.dp))
                        Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            item { SectionHeading("کتابخانه حقوقی ویداد", "سه فضای مستقل برای مطالعه و پژوهش") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    MainFeatureCard("بانک قوانین", "قوانین و مقررات، جست‌وجو و دسته‌بندی موضوعی", Icons.Default.Gavel, onBank)
                    MainFeatureCard("جزوات", "جزوات درسی، آموزشی و آزمونی در بخشی مستقل", Icons.Default.Description) { onModule("notes") }
                    MainFeatureCard("کتابخانه", "کتاب‌ها، مقاله‌ها و منابع علمی و پژوهشی", Icons.Default.LocalLibrary) { onModule("library") }
                }
            }
            item { SectionHeading("ابزارها و منابع تکمیلی", "امکانات تخصصی در دسترس از صفحه اصلی") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeTile("آراء وحدت رویه", "آرای دیوان عالی", Icons.Default.AccountBalance, Modifier.weight(1f)) { onModule("precedents") }
                        HomeTile("نظریات مشورتی", "دیدگاه‌های حقوقی", Icons.Default.Forum, Modifier.weight(1f)) { onModule("opinions") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeTile("نشست‌های قضایی", "دیدگاه‌های قضایی", Icons.Default.Groups, Modifier.weight(1f)) { onModule("sessions") }
                        HomeTile("ترمینولوژی", "واژه‌نامه حقوقی", Icons.Default.Translate, Modifier.weight(1f)) { onModule("terminology") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeTile("محاسبات حقوقی", "ابزارهای محاسباتی", Icons.Default.Calculate, Modifier.weight(1f)) { onModule("calculators") }
                        HomeTile("دستیار وکیل", "یادداشت و یادآور", Icons.Default.WorkspacePremium, Modifier.weight(1f)) { onModule("lawyer") }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFFE8EEE2), RoundedCornerShape(16.dp)).padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$savedCount مورد", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("نشان‌شده‌های من", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Bookmarks, null, tint = Forest)
                }
            }
        }
    }
}

@Composable
private fun MainFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ChevronLeft, null, tint = Muted)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            Spacer(Modifier.width(13.dp))
            Box(Modifier.size(45.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Forest, modifier = Modifier.size(23.dp))
            }
        }
    }
}

@Composable
private fun HomeTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = modifier.height(142.dp),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAF5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.End) {
            Box(Modifier.size(42.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Forest, modifier = Modifier.size(22.dp))
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun BankScreen(
    query: String, onQuery: (String) -> Unit,
    category: String?, onCategory: (String?) -> Unit,
    showSavedOnly: Boolean,
    saved: Set<String>, onSave: (Law) -> Unit,
    onOpen: (Law) -> Unit, onBack: () -> Unit
) {
    val visible = laws.filter {
        (!showSavedOnly || it.title in saved) &&
            (category == null || it.category == category) &&
            (query.isBlank() || it.title.contains(query.trim(), true) ||
                it.description.contains(query.trim(), true) || it.category.contains(query.trim(), true))
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("بانک قوانین", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("قوانین بر اساس حوزه حقوقی", color = Color.White.copy(alpha = .7f), fontSize = 10.sp)
            }
            Icon(Icons.Default.MenuBook, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(25.dp))
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item { SearchBox(query, onQuery) }
            if (category == null && !showSavedOnly) {
                item { SectionHeading("حوزه‌های حقوقی", "برای مشاهده قوانین، یک حوزه را انتخاب کن") }
                items(lawCategories) { item -> CategoryCard(item, laws.count { law -> law.category == item.title }) { onCategory(item.title) } }
                item { Text("فهرست قوانین موجود در این نسخه: " + laws.size + " عنوان", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
            } else {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(visible.size.toString() + " عنوان", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (showSavedOnly) "نشان‌شده‌های من" else category.orEmpty(), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    TextButton(onClick = { onCategory(null); onQuery("") }) {
                        Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("همه حوزه‌ها", fontSize = 11.sp)
                    }
                }
                if (visible.isEmpty()) item { EmptyState() }
                else items(visible) { law -> LawCard(law, law.title in saved, onOpen = { onOpen(law) }, onSave = { onSave(law) }) }
            }
        }
    }
}

@Composable
private fun CategoryCard(item: LawCategory, count: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAF5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ChevronLeft, null, tint = Muted, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (count > 0) count.toString() + " قانون" else "در حال تکمیل", color = Muted, fontSize = 9.sp)
            Spacer(Modifier.weight(1f))
            Column(Modifier.weight(3f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(item.subtitle, color = Muted, fontSize = 10.sp)
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(43.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(item.icon, null, tint = Forest, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun TopHeader() {
    Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 20.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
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
        value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("نام قانون یا موضوع موردنظر...", fontSize = 12.sp, color = Muted) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Forest) },
        trailingIcon = if (value.isNotEmpty()) ({ IconButton(onClick = { onChange("") }) { Icon(Icons.Default.Close, "پاک کردن") } }) else null,
        singleLine = true, shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Forest, unfocusedBorderColor = Line,
            focusedContainerColor = Color(0xFFF9FBF7), unfocusedContainerColor = Color(0xFFF9FBF7)
        )
    )
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(subtitle, fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Normal)
    }
}

@Composable
private fun LawCard(law: Law, isSaved: Boolean, onOpen: () -> Unit, onSave: () -> Unit) {
    Card(
        onClick = onOpen, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSave, modifier = Modifier.size(34.dp)) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "نشان‌کردن قانون", tint = if (isSaved) Forest else Muted, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(law.title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(law.description, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.End)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(law.tag, color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    Box(Modifier.size(3.dp).background(Gold, CircleShape))
                    Text(law.category, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Normal)
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(42.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Description, null, tint = Forest, modifier = Modifier.size(21.dp))
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.SearchOff, null, tint = Muted, modifier = Modifier.size(34.dp))
        Text("موردی پیدا نشد", color = Ink, fontWeight = FontWeight.Medium)
        Text("عبارت جست‌وجو یا دسته‌بندی را تغییر بده.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LawDetail(law: Law, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text("مشخصات قانون", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.End) {
            Box(Modifier.size(54.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Gavel, null, tint = Forest, modifier = Modifier.size(27.dp))
            }
            Text(law.title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            Text(law.description, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.End)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(law.tag, fontSize = 10.sp) })
                AssistChip(onClick = {}, label = { Text(law.category, fontSize = 10.sp) })
            }
            HorizontalDivider(color = Line)
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF7)), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("وضعیت متن قانون", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("این نسخه، فهرست و دسته‌بندی قوانین را در اختیار می‌گذارد. متن کامل و تنقیح‌شده این قانون هنوز به بانک داده اپ اضافه نشده و برای جلوگیری از نمایش متن ناقص یا نادرست، در این صفحه درج نشده است.", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp, textAlign = TextAlign.End)
                }
            }
            OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isSaved) "حذف از نشان‌شده‌ها" else "نشان‌کردن قانون", fontWeight = FontWeight.Medium)
            }
        }
    }
}
