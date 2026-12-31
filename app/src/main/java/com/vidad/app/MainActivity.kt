package com.vidad.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import coil.compose.AsyncImage
import androidx.compose.runtime.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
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
private val IranSansX = FontFamily(
    Font(R.font.iransansx_thin, FontWeight.Thin),
    Font(R.font.iransansx_ultralight, FontWeight.ExtraLight),
    Font(R.font.iransansx_light, FontWeight.Light),
    Font(R.font.iransansx_regular, FontWeight.Normal),
    Font(R.font.iransansx_medium, FontWeight.Medium),
    Font(R.font.iransansx_demibold, FontWeight.SemiBold),
    Font(R.font.iransansx_bold, FontWeight.Bold),
    Font(R.font.iransansx_extrabold, FontWeight.ExtraBold),
    Font(R.font.iransansx_black, FontWeight.Black),
    Font(R.font.iransansx_heavy, FontWeight(950))
)
private val VidadTypography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = IranSansX),
        displayMedium = t.displayMedium.copy(fontFamily = IranSansX),
        displaySmall = t.displaySmall.copy(fontFamily = IranSansX),
        headlineLarge = t.headlineLarge.copy(fontFamily = IranSansX),
        headlineMedium = t.headlineMedium.copy(fontFamily = IranSansX),
        headlineSmall = t.headlineSmall.copy(fontFamily = IranSansX),
        titleLarge = t.titleLarge.copy(fontFamily = IranSansX),
        titleMedium = t.titleMedium.copy(fontFamily = IranSansX),
        titleSmall = t.titleSmall.copy(fontFamily = IranSansX),
        bodyLarge = t.bodyLarge.copy(fontFamily = IranSansX),
        bodyMedium = t.bodyMedium.copy(fontFamily = IranSansX),
        bodySmall = t.bodySmall.copy(fontFamily = IranSansX),
        labelLarge = t.labelLarge.copy(fontFamily = IranSansX),
        labelMedium = t.labelMedium.copy(fontFamily = IranSansX),
        labelSmall = t.labelSmall.copy(fontFamily = IranSansX)
    )
}

private fun parseLocalizedLong(value: String): Long? {
    val normalized = buildString {
        value.forEach { ch ->
            append(
                when (ch) {
                    in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                    in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                    else -> ch
                }
            )
        }
    }
    return normalized.toLongOrNull()
}

private data class Law(val title: String, val category: String, val description: String, val tag: String, val sourceUrl: String? = null, val sourceLabel: String? = null, val sourceNote: String? = null, val fullText: String = "", val relatedRulings: List<Pair<String, String>> = emptyList(), val assetPath: String? = null, val unitLabel: String = "ماده")
private data class LawCategory(val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private fun readConstitutionText(context: android.content.Context): String = runCatching {
    context.assets.list("laws/constitution").orEmpty()
        .filter { it.endsWith(".txt") }
        .sorted()
        .joinToString("\n\n") { fileName ->
            context.assets.open("laws/constitution/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
}.getOrDefault("")

private data class StructuredLawArticle(val number: String, val text: String)
private data class StructuredLawSection(val title: String, val articles: List<StructuredLawArticle>)

private fun persianDigits(value: Int): String = persianDigits(value.toString())
private fun persianDigits(value: String): String = value.map { ch ->
    if (ch in '0'..'9') ('۰'.code + (ch.code - '0'.code)).toChar() else ch
}.joinToString("")

private fun readStructuredLawSections(context: android.content.Context, assetPath: String): List<StructuredLawSection> = runCatching {
    val raw = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
    if (raw.startsWith("[")) {
        val records = org.json.JSONArray(raw)
        val grouped = linkedMapOf<String, MutableList<StructuredLawArticle>>()
        for (i in 0 until records.length()) {
            val row = records.getJSONObject(i)
            val section = row.optString("chapter_title").ifBlank { "متن قانون" }
            val number = row.optString("article").ifBlank { row.optString("number") }
            val text = row.optString("text")
            if (number.isNotBlank() && text.isNotBlank()) {
                grouped.getOrPut(section) { mutableListOf() }.add(StructuredLawArticle(number, text))
            }
        }
        grouped.map { (title, articles) -> StructuredLawSection(title, articles) }
    } else {
        val root = org.json.JSONObject(raw)
        val sections = root.getJSONArray("sections")
        buildList {
            for (i in 0 until sections.length()) {
                val section = sections.getJSONObject(i)
                val rows = section.getJSONArray("articles")
                val articles = buildList {
                    for (j in 0 until rows.length()) {
                        val row = rows.getJSONObject(j)
                        add(StructuredLawArticle(row.get("number").toString(), row.getString("text")))
                    }
                }
                add(StructuredLawSection(section.getString("title"), articles))
            }
        }
    }
}.getOrDefault(emptyList())
private data class UnityPrecedent(
    val number: Int,
    val date: String,
    val subject: String,
    val text: String,
    val sourceUrl: String,
    val verificationStatus: String
)

private fun readUnityPrecedents(context: android.content.Context): List<UnityPrecedent> = runCatching {
    val raw = context.assets.open("caselaw/supreme_court_unity_precedents.json")
        .bufferedReader(Charsets.UTF_8).use { it.readText() }
    val records = org.json.JSONObject(raw).getJSONArray("records")
    buildList {
        for (index in 0 until records.length()) {
            val item = records.getJSONObject(index)
            add(UnityPrecedent(
                number = item.optInt("number"),
                date = item.optString("date"),
                subject = item.optString("subject"),
                text = item.optString("text"),
                sourceUrl = item.optString("source_url"),
                verificationStatus = item.optString("verification_status")
            ))
        }
    }.sortedByDescending { it.number }
}.getOrDefault(emptyList())

private val lawCategories = listOf(
 LawCategory("حقوق اساسی و حکمرانی","قانون اساسی، انتخابات، حقوق ملت و نهادهای حاکمیتی",Icons.Default.AccountBalance),
 LawCategory("اداره عمومی و نظارت","ساختار دستگاه‌های عمومی، نظارت اداری و سلامت اداری",Icons.Default.Policy),
 LawCategory("استخدام و خدمات عمومی","استخدام، حقوق و تکالیف کارکنان و خدمت عمومی",Icons.Default.Work),
 LawCategory("کار و روابط کار","روابط کارگر و کارفرما، قرارداد کار و حقوق کارگران",Icons.Default.Work),
 LawCategory("بیمه و تأمین اجتماعی","بیمه‌های اجتماعی، درمانی، بیکاری و مسئولیت‌های بیمه‌ای",Icons.Default.HealthAndSafety),
 LawCategory("موجر و مستأجر","اجاره، تخلیه، سرقفلی و روابط استیجاری",Icons.Default.HomeWork),
 LawCategory("اموال، مالکیت و قراردادها","مالکیت، تعهدات، معاملات و مسئولیت مدنی",Icons.Default.Gavel),
 LawCategory("خانواده و امور حسبی","ازدواج، طلاق، حضانت، ارث و امور حسبی",Icons.Default.FamilyRestroom),
 LawCategory("شرکت‌ها و اشخاص حقوقی","تأسیس، اداره، ادغام و انحلال شرکت‌ها",Icons.Default.BusinessCenter),
 LawCategory("اسناد تجاری و چک","چک، سفته، برات و اسناد تجاری",Icons.Default.ReceiptLong),
 LawCategory("جرایم و مجازات‌ها","جرایم عمومی و اختصاصی و ضمانت‌اجراهای کیفری",Icons.Default.Gavel),
 LawCategory("دادرسی و اجرای احکام","آیین دادرسی، صلاحیت مراجع و اجرای احکام",Icons.Default.AccountBalance),
 LawCategory("وکالت و نهادهای حقوقی","وکالت، کارشناسی رسمی و نهادهای حرفه‌ای حقوقی",Icons.Default.Gavel),
 LawCategory("مالیات و گمرک","مالیات‌های مستقیم و غیرمستقیم و امور گمرکی",Icons.Default.ReceiptLong),
 LawCategory("بانک، پول و بازار سرمایه","بانکداری، سیاست پولی، اوراق بهادار و بازار سرمایه",Icons.Default.AccountBalance),
 LawCategory("ثبت و اسناد رسمی","ثبت اسناد، ثبت احوال و دفاتر اسناد رسمی",Icons.Default.Description),
 LawCategory("اراضی، املاک و ساختمان","اراضی، املاک، آپارتمان‌ها و ساخت‌وساز",Icons.Default.HomeWork),
 LawCategory("محیط زیست و منابع طبیعی","آب، هوا، پسماند، جنگل‌ها و حیات‌وحش",Icons.Default.Forest),
 LawCategory("مالکیت فکری و فناوری","حقوق مؤلف، اختراع، علائم تجاری و تجارت الکترونیکی",Icons.Default.Lightbulb),
 LawCategory("تابعیت و امور ایرانیان","تابعیت، اتباع خارجی و ایرانیان خارج از کشور",Icons.Default.AccountBalance),
 LawCategory("حمایت‌های اجتماعی و ایثارگران","حمایت از گروه‌های خاص و خدمات اجتماعی",Icons.Default.HealthAndSafety),
 LawCategory("برنامه، بودجه و توسعه","برنامه‌های توسعه، بودجه و اسناد مالی عمومی",Icons.Default.ReceiptLong),
 LawCategory("آیین‌نامه‌ها و مصوبات","آیین‌نامه‌ها، تصویب‌نامه‌ها و مصوبات مراجع",Icons.Default.MenuBook),
 LawCategory("بخشنامه‌ها و دستورالعمل‌ها","بخشنامه‌ها و دستورالعمل‌های اجرایی",Icons.Default.Article),
 LawCategory("اساسنامه‌ها","اساسنامه نهادها، شرکت‌ها و سازمان‌ها",Icons.Default.Domain),
 LawCategory("قوانین و مقررات متفرقه","سایر قوانین و مقررات مستقل",Icons.Default.FolderOpen)
)

private val laws: List<Law> = listOf(
 Law("قانون اساسی جمهوری اسلامی ایران","حقوق اساسی و حکمرانی","اصول بنیادین نظام سیاسی و حقوق ملت","مصوب ۱۳۵۸؛ بازنگری ۱۳۶۸", sourceUrl = "https://qavanin.ir/Law/PrintText/?IDS=6623702055317218729&font=", sourceLabel = "سامانه ملی قوانین و مقررات", sourceNote = "پیوند متن قانون اساسی در سامانه قوانین؛ نسخه جاری با بازنگری ۱۳۶۸."),
 Law("قانون اساسی جمهوری پنجم فرانسه","حقوق اساسی و حکمرانی","متن قانون اساسی ۴ اکتبر ۱۹۵۸ فرانسه؛ نسخه جاری با آخرین بازنگری قانون اساسی ۸ مارس ۲۰۲۴","مصوب ۴ اکتبر ۱۹۵۸؛ آخرین بازنگری ۸ مارس ۲۰۲۴", sourceUrl = "https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000571356/", sourceLabel = "Légifrance ـ پایگاه رسمی قوانین فرانسه", sourceNote = "متن رسمی فرانسوی قانون اساسی؛ داده Légifrance آخرین به‌روزرسانی متن را ۱۰ مارس ۲۰۲۴ اعلام می‌کند. متن کامل در منبع رسمی قابل مشاهده است."),
 Law("قانون همه‌پرسی در جمهوری اسلامی ایران","حقوق اساسی و حکمرانی","قواعد برگزاری همه‌پرسی","مصوب ۱۳۶۸"),
 Law("قانون انتشار و دسترسی آزاد به اطلاعات","قوانین و مقررات متفرقه","حق دسترسی به اطلاعات عمومی","مصوب ۱۳۸۸"),
 Law("قانون شفافیت و نظارت بر تأمین مالی فعالیت‌های انتخاباتی","حقوق اساسی و حکمرانی","شفافیت منابع مالی فعالیت‌های انتخاباتی","مصوب ۱۳۹۸"),
 Law("قانون ارتقای سلامت نظام اداری و مقابله با فساد","اداره عمومی و نظارت","پیشگیری از فساد و ارتقای سلامت اداری","مصوب ۱۳۹۰"),
 Law("قانون نحوه فعالیت احزاب و گروه‌های سیاسی","حقوق اساسی و حکمرانی","شرایط تأسیس، فعالیت، حقوق و مسئولیت‌های احزاب و جبهه‌های سیاسی؛ مشتمل بر ۲۳ ماده","مصوب ۱۳۹۵", sourceUrl = "https://hoghogh.ai/laws/قانون-نحوه-فعالیت-احزاب-و-گروههای-سیاسی", sourceLabel = "پایگاه حقوقی حقوق‌اِی؛ منبع متن رسمی مرکز پژوهش‌های مجلس", sourceNote = "صفحه متن ۲۳ ماده‌ای و فهرست قوانین اصلاحی و مرتبط را ارائه می‌کند."),
 Law("قانون انتخابات مجلس شورای اسلامی","حقوق اساسی و حکمرانی","تشریفات، شرایط انتخاب‌کنندگان و انتخاب‌شوندگان و فرایند انتخابات مجلس؛ همراه با اصلاحات بعدی","مصوب ۱۳۷۸؛ اصلاحات و الحاقات بعدی تا دست‌کم ۱۴۰۲", sourceUrl = "https://hoghogh.ai/laws/قانون-انتخابات-مجلس-شورای-اسلامی", sourceLabel = "پایگاه حقوقی حقوق‌اِی؛ منبع متن رسمی مرکز پژوهش‌های مجلس", sourceNote = "متن تجمیعی مشتمل بر ۱۱۵ ماده و فهرست اصلاحات متعدد، از جمله اصلاحات ۱۴۰۲؛ پیش از استفاده در هر انتخابات باید آخرین اصلاحات کنترل شود."),
 Law("قانون دیوان عدالت اداری","اداره عمومی و نظارت","صلاحیت و تشکیلات مرجع نظارت قضایی بر اداره","اصلاحی ۱۴۰۲", assetPath = "laws/full/administrative-justice-court-law.json"),
 Law("قانون مدیریت خدمات کشوری","استخدام و خدمات عمومی","نظام اداری و حقوق و تکالیف کارکنان دولت","مصوب ۱۳۸۶"),
 Law("قانون رسیدگی به تخلفات اداری","اداره عمومی و نظارت","تخلفات و ضمانت‌اجراهای اداری کارکنان","مصوب ۱۳۷۲", assetPath = "laws/full/administrative-violations-law.json"),
 Law("قانون محاسبات عمومی کشور","اداره عمومی و نظارت","قواعد مالی و محاسباتی دستگاه‌های عمومی","مصوب ۱۳۶۶"),
 Law("قانون برگزاری مناقصات","اداره عمومی و نظارت","تشریفات معاملات و مناقصات عمومی","مصوب ۱۳۸۳"),
 Law("قانون تعیین حدود وظایف و اختیارات و مسئولیت‌های ریاست جمهوری","اداره عمومی و نظارت","حدود اختیارات و مسئولیت‌های رئیس‌جمهور","مصوب ۱۳۶۵"),
 Law("قانون تشکیلات و وظایف و انتخابات شوراهای اسلامی کشور و انتخاب شهرداران","حقوق اساسی و حکمرانی","ساختار و وظایف شوراها و شهرداری‌ها","مصوب ۱۳۷۵"),
 Law("قانون شهرداری","اداره عمومی و نظارت","تشکیلات، وظایف و اختیارات شهرداری‌ها و شوراهای مرتبط","مصوب ۱۳۳۴؛ با اصلاحات بعدی"),
 Law("قانون دیوان محاسبات کشور","اداره عمومی و نظارت","تشکیلات، صلاحیت و نظارت مالی دیوان محاسبات کشور","مصوب ۱۳۶۱"),
 Law("قانون برنامه و بودجه کشور","اداره عمومی و نظارت","چارچوب برنامه‌ریزی و بودجه‌ریزی عمومی کشور","مصوب ۱۳۵۱"),
 Law("قانون خدمت وظیفه عمومی","استخدام و خدمات عمومی","قواعد عمومی خدمت وظیفه، مشمولیت، معافیت و رسیدگی به وضعیت مشمولان؛ با اصلاحات بعدی","مصوب ۱۳۶۳/۰۷/۲۹؛ اصلاحات مهم ۱۳۹۰", sourceUrl = "https://rc.majlis.ir/fa/law/show/90966", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن مرکز پژوهش‌های مجلس؛ قانون مشتمل بر ۶۶ ماده در متن موجود است و اصلاحات بعدی، از جمله اصلاحات ۱۳۹۰، باید در بررسی هر ماده لحاظ شوند."),
 Law("قانون درآمد پایدار و هزینه شهرداری‌ها و دهیاری‌ها","اداره عمومی و نظارت","منابع درآمدی پایدار و چارچوب هزینه‌کرد شهرداری‌ها و دهیاری‌ها","مصوب ۱۴۰۱/۰۴/۰۱؛ ابلاغ ۱۴۰۱/۰۵/۰۹", sourceUrl = "https://rc.majlis.ir/fa/law/show/1748781", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن رسمی مرکز پژوهش‌های مجلس؛ تصویب در ۱۴۰۱/۰۴/۰۱ و ابلاغ در ۱۴۰۱/۰۵/۰۹."),
 Law("قانون ممنوعیت تصدی بیش از یک شغل","اداره عمومی و نظارت","ممنوعیت جمع برخی سمت‌ها و مشاغل عمومی و تعیین استثناهای قانونی","مصوب ۱۳۷۳", sourceUrl = "https://hoghogh.ai/laws/قانون-ممنوعیت-تصدی-بیش-از-یک-شغل/1", sourceLabel = "پایگاه حقوقی حقوق‌اِی؛ با ارجاع به متن قانونی", sourceNote = "قانون یک ماده‌ای؛ قلمرو شمول و استثناها باید با متن قانون اساسی و قوانین خاص استخدامی تطبیق داده شود."),
 Law("قانون ممنوعیت به‌کارگیری بازنشستگان","استخدام و خدمات عمومی","ممنوعیت به‌کارگیری بازنشستگان در دستگاه‌های مشمول بودجه عمومی، با استثناها و اصلاحات قانونی","مصوب ۱۳۹۵/۰۲/۲۰؛ اصلاحی ۱۳۹۷/۰۶/۰۶", sourceUrl = "https://lawlex.ir/laws/mmnvait-kargiri-baznshstgan", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن یک ماده‌ای با اصلاحیه ۱۳۹۷؛ استثناهای تبصره ۱ در اعمال قانون تعیین‌کننده‌اند."),
 Law("قانون کار","کار و روابط کار","روابط کارگر و کارفرما و شرایط کار؛ مشتمل بر ۲۰۳ ماده","مصوب ۱۳۶۹/۰۸/۲۹", sourceUrl = "https://lawlex.ir/laws/kar", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته ۲۰۳ ماده‌ای. آخرین اصلاحات و الحاقات باید در نسخه مرجع کنترل شود.", assetPath = "laws/full/labor-law.json"),
 Law("قانون بیمه بیکاری","بیمه و تأمین اجتماعی","حمایت بیمه‌ای از بیکاران واجد شرایط؛ مشتمل بر ۱۴ ماده","مصوب ۱۳۶۹/۰۶/۲۶", sourceUrl = "https://lawlex.ir/laws/bime-bikari", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته ۱۴ ماده‌ای؛ شرایط شمول، استثناها و نحوه محاسبه مقرری در متن قانون آمده است."),
 Law("قانون ساماندهی و حمایت از مشاغل خانگی","کار و روابط کار","ساماندهی و حمایت از مشاغل خانگی و ایجاد زمینه اشتغال در فضای مسکونی؛ با اصلاحات و الحاقات بعدی","مصوب ۱۳۸۹/۰۲/۲۲", sourceUrl = "https://www.ekhtebar.ir/قانون-ساماندهی-و-حمایت-از-مشاغل-خانگی/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "قانون در متن منتشرشده با اصلاحات و الحاقات بعدی ارائه شده است؛ شرایط حمایت و مجوزها باید با آخرین مقررات اجرایی کنترل شود."),
 Law("قانون تعیین عیدی و پاداش سالانه کارگران","کار و روابط کار","مقررات عیدی و پاداش سالانه کارگران","مصوب ۱۳۷۰"),
 Law("قانون تأمین اجتماعی","بیمه و تأمین اجتماعی","بیمه‌شدگان، تعهدات و حمایت‌های تأمین اجتماعی؛ مشتمل بر ۱۱۸ ماده","مصوب ۱۳۵۴/۰۴/۰۳", sourceUrl = "https://lawlex.ir/laws/tamin-ejtemaee", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته ۱۱۸ ماده‌ای؛ اصلاحات متعدد دارد و برای استناد باید وضعیت هر ماده کنترل شود.", assetPath = "laws/full/social-security-law.json"),
 Law("قانون بیمه","بیمه و تأمین اجتماعی","قواعد عمومی قرارداد بیمه","مصوب ۱۳۱۶", assetPath = "laws/full/insurance-law.json"),
 Law("قانون بیمه اجباری خسارات واردشده به شخص ثالث در اثر حوادث ناشی از وسایل نقلیه","بیمه و تأمین اجتماعی","بیمه اجباری شخص ثالث و جبران خسارت","مصوب ۱۳۹۵", assetPath = "laws/full/third-party-insurance-law.json"),
 Law("قانون بیمه اجتماعی کارگران ساختمانی","بیمه و تأمین اجتماعی","پوشش بیمه‌ای کارگران ساختمانی","مصوب ۱۳۸۶"),
 Law("قانون بیمه همگانی خدمات درمانی کشور","بیمه و تأمین اجتماعی","چارچوب پوشش همگانی خدمات درمانی","مصوب ۱۳۷۳"),
 Law("قانون ساختار نظام جامع رفاه و تأمین اجتماعی","بیمه و تأمین اجتماعی","ساختار نظام رفاه و تأمین اجتماعی","مصوب ۱۳۸۳"),
 Law("قانون بیمه محصولات کشاورزی","بیمه و تأمین اجتماعی","پوشش بیمه‌ای محصولات و فعالیت‌های کشاورزی","مصوب ۱۳۶۲"),
 Law("قانون مدنی","اموال، مالکیت و قراردادها","اشخاص، اموال، قراردادها، خانواده و ادله اثبات؛ ۱۳۳۵ ماده اصلی و یک ماده مکرر در ۲۰ بخش","مصوب ۱۳۰۷ تا ۱۳۱۴؛ با اصلاحات بعدی", sourceUrl = "https://qavanin.ir/Law/PrintText/?IDS=12021850837713548188&font=", sourceLabel = "سامانه ملی قوانین و مقررات کشور", sourceNote = "مجموعه ۱۳۳۵ ماده اصلی به‌علاوه ماده ۱۳۲۸ مکرر (در مجموع ۱۳۳۶ رکورد) در ۲۰ بخش از مخزن داده‌های بات ویداد وارد شده است؛ پیوستگی شماره‌های اصلی و خالی‌نبودن متن‌ها کنترل شده، اما مقابله نهایی همه مواد با متن رسمی تنقیح‌شده هنوز کامل نشده است.", assetPath = "laws/civil-code.json"),
 Law("قانون مسئولیت مدنی","اموال، مالکیت و قراردادها","مسئولیت جبران خسارات مادی و معنوی","مصوب ۱۳۳۹", assetPath = "laws/full/civil-liability-law.json"),
 Law("قانون روابط موجر و مستأجر","موجر و مستأجر","قواعد روابط استیجاری","مصوب ۱۳۷۶", assetPath = "laws/full/landlord-tenant-law-1356.json"),
 Law("قانون حمایت خانواده","خانواده و امور حسبی","دادگاه خانواده و دعاوی و امور خانوادگی","مصوب ۱۳۹۱", assetPath = "laws/full/family-protection-law.json"),
 Law("قانون امور حسبی","خانواده و امور حسبی","امور حسبی، قیمومت و ترکه","مصوب ۱۳۱۹", assetPath = "laws/full/hosbi-law.json"),
 Law("قانون حمایت از اطفال و نوجوانان","خانواده و امور حسبی","حمایت و مداخله قانونی در وضعیت مخاطره‌آمیز","مصوب ۱۳۹۹"),
 Law("قانون ثبت احوال","ثبت و اسناد رسمی","ثبت ولادت، وفات، ازدواج، طلاق و وقایع سجلی","مصوب ۱۳۵۵؛ با اصلاحات بعدی"),
 Law("قانون حمایت از حقوق مصرف‌کنندگان","اموال، مالکیت و قراردادها","حقوق مصرف‌کننده و تعهدات عرضه‌کنندگان کالا و خدمات","مصوب ۱۳۸۸", assetPath = "laws/full/consumer-rights-law.json"),
 Law("قانون تملک آپارتمان‌ها","اموال، مالکیت و قراردادها","مالکیت اختصاصی و مشترک در آپارتمان‌ها","مصوب ۱۳۴۳", assetPath = "laws/full/apartment-ownership-law.json"),
 Law("قانون تجارت","شرکت‌ها و اشخاص حقوقی","تجار، شرکت‌های تجاری، اسناد و ورشکستگی؛ مشتمل بر ۵۲۷ ماده در متن منتشرشده","مصوب ۱۳۱۱/۰۲/۱۳", sourceUrl = "https://lawlex.ir/laws/tejarat", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته قانون تجارت. مقررات شرکت‌های سهامی عمدتاً در لایحه اصلاح قسمتی از قانون تجارت ۱۳۴۷ آمده و جداگانه ثبت شده است.", assetPath = "laws/full/commercial-code.json"),
 Law("لایحه قانونی اصلاح قسمتی از قانون تجارت","شرکت‌ها و اشخاص حقوقی","قواعد شرکت‌های سهامی","مصوب ۱۳۴۷", assetPath = "laws/full/joint-stock-companies-act.json"),
 Law("قانون اداره تصفیه امور ورشکستگی","شرکت‌ها و اشخاص حقوقی","تشکیلات و فرایند تصفیه ورشکستگی","مصوب ۱۳۱۸"),
 Law("قانون صدور چک","اسناد تجاری و چک","صدور، انتقال و ضمانت‌اجراهای چک","مصوب ۱۳۵۵؛ اصلاحات بعدی", assetPath = "laws/full/check-issuance-law.json"),
 Law("قانون بازار اوراق بهادار جمهوری اسلامی ایران","بانک، پول و بازار سرمایه","نظام بازار سرمایه و نهادهای مالی","مصوب ۱۳۸۴", assetPath = "laws/full/securities-market-law.json"),
 Law("قانون اجرای سیاست‌های کلی اصل چهل‌وچهارم قانون اساسی","حقوق اساسی و حکمرانی","چارچوب واگذاری‌ها، رقابت، انحصار و ساختار بخش‌های اقتصادی؛ مشتمل بر ۹۲ ماده و ۹۰ تبصره در متن اولیه","مصوب ۱۳۸۷؛ با اصلاحات بعدی", sourceUrl = "https://www.mcls.gov.ir/fa/law/260/قانون-اجرای-سیاستهای-کلی-اصل-چهل-و-چهارم-44-قانون-اساسی", sourceLabel = "وزارت تعاون، کار و رفاه اجتماعی ـ پایگاه قوانین", sourceNote = "نسخه اولیه مشتمل بر ۹۲ ماده و ۹۰ تبصره است؛ قانون اصلاحات متعدد دارد و آخرین نسخه تجمیعی باید ملاک قرار گیرد."),
 Law("قانون ثبت شرکت‌ها","شرکت‌ها و اشخاص حقوقی","قواعد ثبت و اعلان شرکت‌ها و مؤسسات تجاری","مصوب ۱۳۱۰؛ با اصلاحات بعدی"),
 Law("قانون مجازات اسلامی","جرایم و مجازات‌ها","کتاب‌های اول تا چهارم: کلیات، حدود، قصاص و دیات؛ کتاب پنجم تعزیرات در قانون مصوب ۱۳۷۵ جداگانه است","مصوب ۱۳۹۲/۰۲/۰۱", sourceUrl = "https://lawlex.ir/laws/mojazat", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "این مدخل فقط کتاب‌های اول تا چهارم قانون مجازات اسلامی ۱۳۹۲ را معرفی می‌کند؛ کتاب پنجم تعزیرات مصوب ۱۳۷۵ در مدخل مستقل قرار دارد.", assetPath = "laws/full/islamic-penal-code-1392.json"),
 Law("قانون مجازات اسلامی ـ کتاب پنجم تعزیرات و مجازات‌های بازدارنده","جرایم و مجازات‌ها","جرایم تعزیری و مجازات‌های بازدارنده؛ مشتمل بر ۲۹۰ ماده در متن منتشرشده","مصوب ۱۳۷۵/۰۳/۰۲؛ با اصلاحات و الحاقات بعدی", sourceUrl = "https://lawlex.ir/laws/taazirat", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "این کتاب جدا از قانون مجازات اسلامی ۱۳۹۲ است و باید اصلاحات و مواد منسوخ آن کنترل شود."),
 Law("قانون مبارزه با مواد مخدر","جرایم و مجازات‌ها","جرایم و مقررات مبارزه با مواد مخدر","مصوب ۱۳۶۷؛ اصلاحات بعدی"),
 Law("قانون تشدید مجازات مرتکبین ارتشاء و اختلاس و کلاهبرداری","جرایم و مجازات‌ها","جرایم فساد مالی و کلاهبرداری","مصوب ۱۳۶۷"),
 Law("قانون جرایم رایانه‌ای","جرایم و مجازات‌ها","جرایم علیه داده‌ها، سامانه‌ها و حریم خصوصی","مصوب ۱۳۸۸", assetPath = "laws/full/computer-crimes-law.json"),
 Law("قانون مبارزه با قاچاق کالا و ارز","جرایم و مجازات‌ها","تخلفات و جرایم قاچاق کالا و ارز","مصوب ۱۳۹۲؛ اصلاحات بعدی"),
 Law("قانون مبارزه با پولشویی","جرایم و مجازات‌ها","جرم‌انگاری و سازوکارهای پیشگیری و مقابله با پولشویی","مصوب ۱۳۸۶؛ اصلاحی ۱۳۹۷", sourceUrl = "https://www.ekhtebar.ir/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D8%B5%D9%84%D8%A7%D8%AD-%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%85%D8%A8%D8%A7%D8%B1%D8%B2%D9%87-%D8%A8%D8%A7-%D9%BE%D9%88%D9%84%D8%B4%D9%88%DB%8C%DB%8C/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "پیوند به متن اصلاحیه ۱۳۹۷؛ برای مطالعه نسخه تجمیعی، اصلاحات بعدی نیز باید بررسی شود.", assetPath = "laws/full/anti-money-laundering-law.json"),
 Law("قانون نحوه اجرای محکومیت‌های مالی","دادرسی و اجرای احکام","ضوابط اجرای محکومیت‌های مالی و اعسار","مصوب ۱۳۹۴", assetPath = "laws/full/financial-judgment-enforcement-law.json"),
 Law("قانون آیین دادرسی دادگاه‌های عمومی و انقلاب در امور مدنی","دادرسی و اجرای احکام","اصول و تشریفات رسیدگی به دعاوی حقوقی؛ مشتمل بر ۵۲۹ ماده","مصوب ۱۳۷۹/۰۱/۲۱", sourceUrl = "https://lawlex.ir/laws/aeen-madani", sourceLabel = "لالکس؛ بازنشر متن منتسب به مرکز پژوهش‌های مجلس", sourceNote = "لالکس تصریح می‌کند مرجع رسمی نیست؛ برای استناد قضایی، متن را با روزنامه رسمی یا سامانه ملی قوانین تطبیق بده.", assetPath = "laws/full/civil-procedure-code.json"),
 Law("قانون آیین دادرسی کیفری","دادرسی و اجرای احکام","تعقیب، تحقیقات مقدماتی، رسیدگی، اعتراض و اجرای احکام کیفری؛ با اصلاحات بعدی","مصوب ۱۳۹۲/۱۲/۰۴", sourceUrl = "https://www.ekhtebar.ir/قانون-آیین-دادرسی-کیفری-مصوب-1392-2/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "صفحه متن قانون، مواد را همراه با اصلاحات و الحاقات بعدی منتشر کرده است؛ متن نهایی باید با آخرین اصلاحات رسمی تطبیق داده شود.", assetPath = "laws/full/criminal-procedure-code.json"),
 Law("قانون اجرای احکام مدنی","دادرسی و اجرای احکام","اجرای احکام و تصمیمات مدنی","مصوب ۱۳۵۶", assetPath = "laws/full/civil-judgment-enforcement-law.json"),
 Law("قانون تشکیل سازمان بازرسی کل کشور","قوانین و مقررات متفرقه","نظارت بر حسن جریان امور و اجرای قوانین","مصوب ۱۳۶۰؛ اصلاحات بعدی"),
 Law("قانون تشکیل دادگاه‌های عمومی و انقلاب","دادرسی و اجرای احکام","ساختار و صلاحیت دادگاه‌های عمومی و انقلاب","مصوب ۱۳۷۳"),
 Law("قانون نظارت بر رفتار قضات","وکالت و نهادهای حقوقی","نظارت بر عملکرد و رفتار قضات و رسیدگی به تخلفات انتظامی و صلاحیت قضایی؛ مشتمل بر ۵۶ ماده","مصوب ۱۳۹۰/۰۷/۱۷؛ ابلاغ ۱۳۹۰/۰۸/۰۷", sourceUrl = "https://rc.majlis.ir/fa/law/show/799728", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن کامل و مشخصات تصویب و ابلاغ در پایگاه رسمی مرکز پژوهش‌های مجلس.", assetPath = "laws/full/judges-conduct-supervision-law.json"),
 Law("قانون کانون کارشناسان رسمی دادگستری","وکالت و نهادهای حقوقی","تشکیل و اداره کانون‌های کارشناسان رسمی، صلاحیت‌ها و انتظامات؛ مشتمل بر ۴۱ ماده","مصوب ۱۳۸۱/۰۱/۱۸", sourceUrl = "https://rc.majlis.ir/fa/law/show/93764", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن کامل رسمی در مرکز پژوهش‌های مجلس؛ مشتمل بر ۴۱ ماده."),
 Law("قانون وکالت","وکالت و نهادهای حقوقی","قواعد پایه وکالت، تکالیف وکلا و انتظامات؛ با اصلاحات و قوانین تکمیلی بعدی","مصوب ۱۳۱۵؛ با اصلاحات بعدی", sourceUrl = "https://hoghogh.ai/laws/قانون-وکالت", sourceLabel = "پایگاه حقوقی حقوق‌اِی؛ منبع متن رسمی qavanin.ir", sourceNote = "متن ۵۸ ماده‌ای با فهرست اصلاحات و مواد منسوخ؛ برای اعمال جاری باید قوانین متأخر از جمله لایحه استقلال کانون وکلا و قوانین تکمیلی هم دیده شوند."),
 Law("قانون کیفیت اخذ پروانه وکالت دادگستری","وکالت و نهادهای حقوقی","ضوابط آزمون، پذیرش کارآموز وکالت و شرایط صدور پروانه؛ مشتمل بر ۷ ماده","مصوب ۱۳۷۶/۰۱/۱۷", sourceUrl = "https://rc.majlis.ir/fa/law/show/92825", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن رسمی مرکز پژوهش‌های مجلس؛ ۷ ماده."),
 Law("قانون شوراهای حل اختلاف","دادرسی و اجرای احکام","ساختار شوراها و صلاحیت‌های قانونی در صلح و سازش و رسیدگی‌های مقرر","مصوب ۱۴۰۲/۰۶/۲۲", sourceUrl = "https://lawlex.ir/laws/shora-1402", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن قانون مصوب ۱۴۰۲ مشتمل بر ۴۱ ماده است. این قانون را نباید با قانون سابق شوراهای حل اختلاف یکی دانست.", assetPath = "laws/full/dispute-resolution-councils-law.json"),
 Law("قانون مالیات‌های مستقیم","مالیات و گمرک","مالیات بر درآمد و دارایی","مصوب ۱۳۶۶؛ اصلاحی ۱۳۹۴", assetPath = "laws/full/direct-taxes-law.json"),
 Law("قانون مالیات بر ارزش افزوده","مالیات و گمرک","مالیات و عوارض عرضه کالا و خدمات","مصوب ۱۴۰۰", assetPath = "laws/full/vat-law.json"),
 Law("قانون مالیات بر خانه‌های خالی","مالیات و گمرک","مالیات بر واحدهای مسکونی مشمول","مصوب ۱۳۹۹"),
 Law("قانون امور گمرکی","مالیات و گمرک","تعاریف، تشکیلات گمرکی، تشریفات و رویه‌های گمرکی","مصوب ۱۳۹۰؛ اصلاحات تا ۱۴۰۱/۰۲/۱۱ در منبع", sourceUrl = "https://www.ekhtebar.ir/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%85%D9%88%D8%B1-%DA%AF%D9%85%D8%B1%D9%83%D9%8A-%D9%85%D8%B5%D9%88%D8%A8-1390/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "منبع، نسخه با اصلاحات تا ۱۱ اردیبهشت ۱۴۰۱ را معرفی می‌کند؛ اصلاحات احتمالی بعدی باید پیش از استناد بررسی شود.", assetPath = "laws/full/customs-law.json"),
 Law("قانون پولی و بانکی کشور","بانک، پول و بازار سرمایه","نظام پولی و وظایف بانک مرکزی","مصوب ۱۳۵۱"),
 Law("قانون عملیات بانکی بدون ربا","بانک، پول و بازار سرمایه","چارچوب عملیات بانکی بدون ربا","مصوب ۱۳۶۲"),
 Law("قانون بانک مرکزی جمهوری اسلامی ایران","بانک، پول و بازار سرمایه","ساختار، وظایف و اختیارات بانک مرکزی","مصوب ۱۴۰۲"),
 Law("قانون پایانه‌های فروشگاهی و سامانه مؤدیان","بانک، پول و بازار سرمایه","الزامات پایانه‌های فروشگاهی، صورتحساب الکترونیکی و سامانه مؤدیان مالیاتی","مصوب ۱۳۹۸/۰۷/۲۱؛ با اصلاحات بعدی", sourceUrl = "https://www.ekhtebar.ir/قانون-پایانه‌های-فروشگاهی-و-سامانه-مؤ/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "قانون پایه سامانه مؤدیان؛ مهلت‌ها و تکالیف آن در قوانین بودجه و اصلاحات بعدی تغییراتی داشته و باید نسخه تجمیعی بررسی شود."),
 Law("قانون ثبت اسناد و املاک","ثبت و اسناد رسمی","ثبت رسمی اسناد و مالکیت املاک","مصوب ۱۳۱۰"),
 Law("قانون افراز و فروش املاک مشاع","اراضی، املاک و ساختمان","افراز و فروش املاک مشاع","مصوب ۱۳۵۷"),
 Law("قانون تعیین تکلیف وضعیت ثبتی اراضی و ساختمان‌های فاقد سند رسمی","اراضی، املاک و ساختمان","تعیین تکلیف برخی املاک فاقد سند رسمی","مصوب ۱۳۹۰"),
 Law("قانون پیش‌فروش ساختمان","اراضی، املاک و ساختمان","تنظیم پیش‌فروش ساختمان، تعهدات طرفین و تشریفات ثبت رسمی؛ مشتمل بر ۲۵ ماده","مصوب ۱۳۸۹/۱۰/۱۲؛ اصلاحات مهم ۱۴۰۱", sourceUrl = "https://lawlex.ir/laws/pishforoosh", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ۲۵ ماده‌ای با اصلاحات از جمله اصلاحات ۱۴۰۱ در مواد مربوط به ثبت رسمی و تعریف پیش‌فروش.", assetPath = "laws/full/building-presale-law.json"),
 Law("قانون دفاتر اسناد رسمی و کانون سردفتران و دفتریاران","ثبت و اسناد رسمی","تشکیلات، وظایف، صلاحیت‌ها و انتظامات دفاتر اسناد رسمی؛ مشتمل بر ۷۶ ماده","مصوب ۱۳۵۴/۰۴/۲۵؛ با اصلاحات بعدی", sourceUrl = "https://rc.majlis.ir/fa/law/show/97347", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن کامل رسمی مرکز پژوهش‌های مجلس؛ مشتمل بر ۷۶ ماده."),
 Law("قانون نظام مهندسی و کنترل ساختمان","اراضی، املاک و ساختمان","نظام حرفه‌ای مهندسی ساختمان، صلاحیت اشخاص و کنترل ساخت‌وساز؛ مشتمل بر ۴۲ ماده","مصوب ۱۳۷۴", sourceUrl = "https://hoghogh.ai/laws/قانون-نظام-مهندسی-و-کنترل-ساختمان", sourceLabel = "پایگاه حقوقی حقوق‌اِی؛ متن رسمی در منبع پیوندشده", sourceNote = "قانون پایه نظام مهندسی و کنترل ساختمان؛ باید اصلاحات و مقررات تکمیلی بعدی جداگانه بررسی شوند."),
 Law("قانون الزام به ثبت رسمی معاملات اموال غیرمنقول","قوانین و مقررات متفرقه","الزام ثبت رسمی معاملات اموال غیرمنقول","مصوب ۱۴۰۳", assetPath = "laws/full/registration-obligation-law.json"),
 Law("قانون حفاظت و بهسازی محیط زیست","محیط زیست و منابع طبیعی","حفاظت و بهسازی محیط زیست","مصوب ۱۳۵۳"),
 Law("قانون شکار و صید","محیط زیست و منابع طبیعی","حفاظت و بهره‌برداری از حیات وحش","مصوب ۱۳۴۶؛ اصلاحات بعدی"),
 Law("قانون توزیع عادلانه آب","محیط زیست و منابع طبیعی","مالکیت و بهره‌برداری از منابع آب","مصوب ۱۳۶۱"),
 Law("قانون حفاظت و بهره‌برداری از جنگل‌ها و مراتع","اراضی، املاک و ساختمان","حفاظت و بهره‌برداری از منابع طبیعی","مصوب ۱۳۴۶"),
 Law("قانون مدیریت پسماندها","محیط زیست و منابع طبیعی","تکالیف مدیریت پسماند و پیشگیری از آثار زیان‌بار آن","مصوب ۱۳۸۳/۰۲/۲۰", sourceUrl = "https://www.ekhtebar.ir/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%85%D8%AF%DB%8C%D8%B1%DB%8C%D8%AA-%D9%BE%D8%B3%D9%85%D8%A7%D9%86%D8%AF%D9%87%D8%A7/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن منتشرشده قانون مصوب ۱۳۸۳؛ آخرین اصلاحات و مقررات مرتبط باید جداگانه کنترل شوند."),
 Law("قانون هوای پاک","محیط زیست و منابع طبیعی","کنترل و کاهش آلودگی هوا و تکالیف دستگاه‌ها و منابع آلاینده","مصوب ۱۳۹۶/۰۴/۲۵", sourceUrl = "https://www.ekhtebar.ir/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%87%D9%88%D8%A7%DB%8C-%D9%BE%D8%A7%DA%A9/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن منتشرشده قانون مصوب ۱۳۹۶؛ اصلاحات و مقررات اجرایی مرتبط باید جداگانه بررسی شوند."),
 Law("قانون حمایت حقوق مؤلفان و مصنفان و هنرمندان","مالکیت فکری و فناوری","حقوق پدیدآورندگان آثار ادبی و هنری","مصوب ۱۳۴۸"),
 Law("قانون ثبت اختراعات، طرح‌های صنعتی و علائم تجاری","مالکیت فکری و فناوری","قانون پیشین مالکیت صنعتی؛ از تاریخ لازم‌الاجراشدن قانون حمایت از مالکیت صنعتی ۱۴۰۳ نسخ شده است","مصوب ۱۳۸۶؛ منسوخ به موجب ماده ۱۵۰ قانون ۱۴۰۳"),
 Law("قانون حمایت از مالکیت صنعتی","مالکیت فکری و فناوری","نظام جدید حمایت از اختراعات، طرح‌های صنعتی و علائم تجاری؛ مشتمل بر ۱۵۰ ماده و ۱۲۸ تبصره","مصوب ۱۴۰۳/۰۳/۰۱؛ تأیید شورای نگهبان ۱۴۰۳/۰۳/۲۳", sourceUrl = "https://rc.majlis.ir/fa/law/print_version/1809131", sourceLabel = "مرکز پژوهش‌های مجلس شورای اسلامی", sourceNote = "متن قانون مشتمل بر ۱۵۰ ماده و ۱۲۸ تبصره است. ماده ۱۵۰ آن، قانون ثبت اختراعات و علائم تجاری مصوب ۱۳۸۶ را از تاریخ لازم‌الاجراشدن قانون جدید نسخ می‌کند."),
 Law("قانون تجارت الکترونیکی","شرکت‌ها و اشخاص حقوقی","داده‌پیام، امضای الکترونیکی و مبادلات الکترونیکی","مصوب ۱۳۸۲", assetPath = "laws/full/electronic-commerce-law.json"),
 Law("قانون تعیین وضعیت تابعیت فرزندان حاصل از ازدواج زنان ایرانی با مردان خارجی","تابعیت و امور ایرانیان","قواعد اعطای تابعیت به فرزندان مشمول","مصوب ۱۳۹۸"),
 Law("قانون حمایت از خانواده و جوانی جمعیت","خانواده و امور حسبی","احکام حمایتی و سیاست‌های جمعیتی و تکالیف دستگاه‌ها در حوزه خانواده","مصوب ۱۴۰۰", assetPath = "laws/full/family-youth-population-law.json"),
 Law("قانون جامع خدمات‌رسانی به ایثارگران","حمایت‌های اجتماعی و ایثارگران","چارچوب خدمات حمایتی، درمانی، مسکن، اشتغال و فرهنگی به ایثارگران؛ مشتمل بر ۷۷ ماده","مصوب ۱۳۹۱/۱۰/۰۲؛ با اصلاحات و الحاقات بعدی", sourceUrl = "https://lawlex.ir/laws/jama-khdmat-rsani-aisargran", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته ۷۷ ماده‌ای با اصلاحات و تبصره‌های الحاقی؛ وضعیت هر حکم باید جداگانه بررسی شود."),
 Law("قانون حمایت از حقوق معلولان","حمایت‌های اجتماعی و ایثارگران","حقوق و تکالیف حمایتی، دسترس‌پذیری و خدمات اجتماعی افراد دارای معلولیت؛ مشتمل بر ۳۴ ماده","مصوب ۱۳۹۶/۱۲/۲۰", sourceUrl = "https://lawlex.ir/laws/hmait-hghvgh-malvlan", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن ساختاریافته ۳۴ ماده‌ای؛ برای بررسی اجرا باید آیین‌نامه‌ها و اصلاحات مرتبط نیز جداگانه دیده شوند."),
 Law("قانون برنامه پنجساله هفتم پیشرفت جمهوری اسلامی ایران","برنامه، بودجه و توسعه","برنامه پنجساله ۱۴۰۳ تا ۱۴۰۷ و تکالیف دستگاه‌های اجرایی و بخش‌های عمومی","مصوب ۱۴۰۳/۰۳/۰۱؛ تأیید مصلحت ۱۴۰۳/۰۴/۰۲", sourceUrl = "https://www.ekhtebar.ir/قانون-برنامه-پنجساله-هفتم-پیشرفت-جمهور-2/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن قانون مصوب مجلس و تأییدشده از حیث مصلحت نظام؛ این قانون دارای احکام متعدد و اصلاحات احتمالی بعدی است."),
 Law("قانون شفافیت قوای سه‌گانه، دستگاه‌های اجرایی و سایر نهادها","حقوق اساسی و حکمرانی","الزامات شفافیت و انتشار اطلاعات برای قوای سه‌گانه، دستگاه‌های اجرایی و نهادهای مشمول","مصوب ۱۴۰۳/۰۲/۱۰", sourceUrl = "https://www.ekhtebar.ir/قانون-شفافیت-قوای-سه-گانه،-دستگاهه/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن ماده‌به‌ماده قانون منتشر شده؛ دامنه شمول آن به دستگاه‌ها و نهادهای مذکور در ماده ۱ وابسته است."),
 Law("قانون حمایت از ایرانیان خارج از کشور","تابعیت و امور ایرانیان","چارچوب حمایت، تسهیل خدمات و ارتباط دستگاه‌های عمومی با ایرانیان مقیم خارج از کشور","مصوب ۱۴۰۴/۰۷/۲۳", sourceUrl = "https://www.ekhtebar.ir/قانون-حمایت-از-ایرانیان-خارج-از-کشور/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن قانون با ماده ۱ و تعریف ایرانیان خارج از کشور منتشر شده است."),
 Law("قانون ملی توسعه هوش مصنوعی","برنامه، بودجه و توسعه","چارچوب ملی توسعه زیست‌بوم هوش مصنوعی و تشکیل سازمان ملی هوش مصنوعی؛ مشتمل بر ۱۲ ماده و ۸ تبصره","مصوب ۱۴۰۵/۰۵/۲۸؛ تأیید شورای نگهبان ۱۴۰۵/۰۶/۰۴", sourceUrl = "https://www.ekhtebar.ir/قانون-ملی-توسعه-هوش-مصنوعی-2/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "قانون جدید با احکام سازمانی و تکالیف دستگاه‌های اجرایی؛ برای استناد باید متن ابلاغی و اصلاحات بعدی کنترل شود."),
 Law("قانون الزامات و احکام مورد نیاز قوانین بودجه‌های سنواتی","برنامه، بودجه و توسعه","الزامات پایه‌ای برای درج احکام مالیاتی، گمرکی و بودجه‌ای در لوایح بودجه سنواتی؛ مشتمل بر ۶ ماده","مصوب ۱۴۰۴/۰۹/۳۰", sourceUrl = "https://www.ekhtebar.ir/قانون-الزامات-و-احکام-مورد-نیاز-قوانین/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "متن منتشرشده شامل ۶ ماده است و چارچوب احکام بودجه‌های سنواتی را تعیین می‌کند."),
 Law("قانون بودجه سال ۱۴۰۵ کل کشور","برنامه، بودجه و توسعه","قانون بودجه سالانه کشور؛ منابع و مصارف عمومی و جداول بودجه سال ۱۴۰۵","مصوب ۱۴۰۴/۱۲/۲۵", sourceUrl = "https://www.ekhtebar.ir/قانون-بودجه-سال-۱۴۰۵-کل-کشور/", sourceLabel = "پایگاه حقوقی اختبار", sourceNote = "قانون بودجه سالانه و محدود به سال ۱۴۰۵ است؛ احکام آن نباید به‌عنوان قواعد دائمی یا بودجه سال‌های بعد تلقی شود."),
 Law("قانون اساسنامه شرکت ملی نفت ایران","شرکت‌ها و اشخاص حقوقی","اساسنامه قانونی شرکت ملی نفت ایران؛ دارای ۸۴ ماده","مصوب ۱۳۹۵/۰۲/۲۱", sourceUrl = "https://lawlex.ir/laws/asasnamh-shrkt-mli-nft", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "متن منتشرشده شامل ۸۴ ماده است. برای استناد نهایی، نسخه و اصلاحات باید با روزنامه رسمی و سامانه ملی قوانین تطبیق داده شود."),
 Law("قانون اساسنامه سازمان آموزش فنی و حرفه‌ای کشور","اساسنامه‌ها","ساختار، وظایف، اختیارات و منابع مالی سازمان آموزش فنی و حرفه‌ای کشور؛ مشتمل بر ۱۸ ماده","مصوب ۱۴۰۲/۱۰/۱۰", sourceUrl = "https://lawlex.ir/laws/asasnamh-sazman-amvzsh-fni-hrfh-ai", sourceLabel = "لالکس؛ با انتساب متن به مرکز پژوهش‌های مجلس", sourceNote = "قانون اساسنامه ۱۸ ماده‌ای مصوب ۱۴۰۲/۱۰/۱۰؛ منبع، متن را به مرکز پژوهش‌های مجلس منتسب می‌کند."),
 Law("آیین‌نامه اجرایی قانون انتشار و دسترسی آزاد به اطلاعات","آیین‌نامه‌ها و مصوبات","نحوه اجرای قانون انتشار و دسترسی آزاد به اطلاعات، از جمله تعاریف و تشریفات دسترسی","مصوب ۱۳۹۳", sourceUrl = "https://www.ekhtebar.ir/%D8%A2%DB%8C%DB%8C%D9%86%E2%80%8C%D9%86%D8%A7%D9%85%D9%87-%D8%A7%D8%AC%D8%B1%D8%A7%DB%8C%DB%8C-%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%86%D8%AA%D8%B4%D8%A7%D8%B1-%D9%88-%D8%AF%D8%B3%D8%AA%D8%B1%D8%B3/", sourceLabel = "پایگاه خبری اختبار", sourceNote = "نسخه متنی منتشرشده در یک پایگاه حقوقی غیردولتی؛ وضعیت و اصلاحات احتمالی باید با سامانه ملی قوانین و مقررات تطبیق داده شود."),
 Law("آیین‌نامه اجرایی قانون پیش‌فروش ساختمان","اراضی، املاک و ساختمان","جزئیات تشریفات ثبتی، اسناد و الزامات اجرایی پیش‌فروش ساختمان؛ مشتمل بر ۲۰ ماده","مصوب ۱۳۹۳/۰۳/۰۷", sourceUrl = "https://law-ir.ir/law/cat/1810/", sourceLabel = "مجموعه قوانین ایران", sourceNote = "متن آیین‌نامه اجرایی مصوب جلسه ۱۳۹۳/۰۳/۰۷؛ منبع غیردولتی است و نسخه نهایی باید با روزنامه رسمی تطبیق داده شود."),
 Law("آیین‌نامه اجرایی قانون حمایت خانواده","خانواده و امور حسبی","قواعد اجرایی مربوط به مراکز مشاوره خانواده، داوری، ملاقات و اجرای احکام خانواده","مصوب ۱۳۹۳/۱۱/۲۷", sourceUrl = "https://adlio.ir/law/%D8%A2%DB%8C%DB%8C%D9%86%E2%80%8C%D9%86%D8%A7%D9%85%D9%87-%D8%A7%D8%AC%D8%B1%D8%A7%DB%8C%DB%8C-%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%AD%D9%85%D8%A7%DB%8C%D8%AA-%D8%AE%D8%A7%D9%86%D9%88%D8%A7%D8%AF%D9%87/", sourceLabel = "عدلیو؛ پایگاه حقوقی غیردولتی", sourceNote = "متن منتشرشده در پایگاه غیردولتی؛ برای استناد قضایی باید با نسخه رسمی مصوبه تطبیق داده شود."),
 Law("درگاه جست‌وجوی مصوبات و تصویب‌نامه‌ها","آیین‌نامه‌ها و مصوبات","مسیر دسترسی به مخزن ملی قوانین و مقررات برای جست‌وجوی مصوبات و تصویب‌نامه‌های منتشرشده","درگاه مرجع", sourceUrl = "https://qavanin.ir/", sourceLabel = "سامانه ملی قوانین و مقررات کشور", sourceNote = "این مدخل، درگاه جست‌وجوی اسناد است و متن یک تصویب‌نامه منفرد محسوب نمی‌شود."),
 Law("مصوبات یکصد و نود و چهارمین جلسه شورای عالی اداری؛ نقشه راه دولت هوشمند","آیین‌نامه‌ها و مصوبات","مصوبه شورای عالی اداری درباره راهبردها و تکالیف دستگاه‌های اجرایی برای دولت هوشمند","مصوب ۱۴۰۳/۱۲/۲۲", sourceUrl = "https://hoghogh.ai/circulars/c-a6e40c82", sourceLabel = "پایگاه حقوقی حقوق‌اِی", sourceNote = "متن کامل در یک پایگاه تجمیع‌کننده حقوقی منتشر شده است؛ برای استناد قطعی، نسخه ابلاغی شورای عالی اداری و پیوست‌های مصوبه باید کنترل شود."),
 Law("تصویب‌نامه تفویض اختیار به استانداران و وزرا","آیین‌نامه‌ها و مصوبات","تصویب‌نامه هیئت وزیران درباره تفویض برخی اختیارات اجرایی به وزرا، معاونان رئیس‌جمهور و استانداران","مصوب ۱۴۰۴/۰۳/۲۸", sourceUrl = "https://hoghogh.ai/circulars/c-c3e1f325", sourceLabel = "پایگاه حقوقی حقوق‌اِی", sourceNote = "صفحه مرجع، متن تصویب‌نامه و اصلاحات بعدی را گزارش می‌کند؛ برای استناد رسمی باید شماره ابلاغی و نسخه نهایی با مرجع دولتی تطبیق داده شود."),
 Law("مجموعه بخشنامه‌های سازمان تأمین اجتماعی","بخشنامه‌ها و دستورالعمل‌ها","درگاه تخصصی انتشار و جست‌وجوی بخشنامه‌ها و اسناد مرتبط با تأمین اجتماعی","سامانه رسمی", sourceUrl = "https://law.tamin.ir/", sourceLabel = "سامانه رسمی قوانین و مقررات تأمین اجتماعی", sourceNote = "این منبع آرشیو تخصصی اسناد تأمین اجتماعی است، نه مجموعه تمام بخشنامه‌های دستگاه‌های کشور."),
 Law("بخشنامه دستمزد مبنای کسر حق بیمه سال ۱۴۰۴","بخشنامه‌ها و دستورالعمل‌ها","ابلاغ سازمان تأمین اجتماعی درباره دستمزد مبنای وصول حق بیمه در سال ۱۴۰۴","مورخ ۱۴۰۴/۰۱/۱۷؛ سند سالانه", sourceUrl = "https://hoghogh.ai/circulars/c-0511cac3", sourceLabel = "پایگاه حقوقی حقوق‌اِی", sourceNote = "این بخشنامه مربوط به سال ۱۴۰۴ است و نباید به‌عنوان نرخ یا ضابطه جاری سال‌های بعد استفاده شود؛ متن و هر اصلاحیه باید از سازمان تأمین اجتماعی بررسی شود."),
 Law("بخشنامه دستمزد مبنای کسر حق بیمه سال ۱۴۰۵","بخشنامه‌ها و دستورالعمل‌ها","ابلاغ سازمان تأمین اجتماعی درباره حداقل و سایر سطوح دستمزد مبنای کسر حق بیمه در سال ۱۴۰۵","مورخ ۱۴۰۵/۰۲/۰۷؛ با اصلاحات و الحاقات بعدی", sourceUrl = "https://tamin.ir/news/item/197716", sourceLabel = "سازمان تأمین اجتماعی", sourceNote = "پیوند رسمی سازمان برای فایل بخشنامه؛ نرخ‌ها مختص سال ۱۴۰۵ هستند و نباید به سال‌های دیگر تعمیم داده شوند.")
 Law("قانون جامع حدنگار (کاداستر) کشور","ثبت و اسناد رسمی","قواعد حدنگاری و ثبت اطلاعات مکانی املاک","مصوب ۱۳۹۳", assetPath = "laws/full/cadastre-law.json"),
 Law("قانون احترام به آزادی‌های مشروع و حفظ حقوق شهروندی","حقوق اساسی و حکمرانی","تضمین حقوق شهروندی در فرایندهای قضایی و اجرایی","مصوب ۱۳۸۳", assetPath = "laws/full/citizen-rights-law.json"),
 Law("قانون نظام صنفی کشور","شرکت‌ها و اشخاص حقوقی","تشکیل و فعالیت واحدهای صنفی و نظارت بر امور صنفی","مصوب ۱۳۸۲", assetPath = "laws/full/trade-unions-law.json"),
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
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(900); showSplash = false }
    var screen by remember { mutableStateOf("home") }
    var activeModule by remember { mutableStateOf("precedents") }
    var activeModuleSection by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var figureCategory by remember { mutableStateOf<String?>(null) }
    var selectedLaw by remember { mutableStateOf<Law?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember { context.getSharedPreferences("vidad_preferences", android.content.Context.MODE_PRIVATE) }
    var saved by remember { mutableStateOf(preferences.getStringSet("saved_laws", emptySet()).orEmpty().toSet()) }
    var recentTitles by remember { mutableStateOf(preferences.getString("recent_laws", "").orEmpty().split("|").filter { it.isNotBlank() }) }
    var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", false)) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var lastBackPress by remember { mutableLongStateOf(0L) }

    BackHandler {
        when {
            selectedLaw != null -> selectedLaw = null
            drawerState.isOpen -> scope.launch { drawerState.close() }
            screen != "home" -> {
                screen = "home"
                category = null
                query = ""
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPress < 2000L) {
                    (context as? android.app.Activity)?.finish()
                } else {
                    lastBackPress = now
                    Toast.makeText(context, "برای خروج، دوباره دکمه بازگشت را بزن", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val backgroundTarget = if (darkMode) Color(0xFF171D17) else Canvas
    val surfaceTarget = if (darkMode) Color(0xFF222B22) else Color(0xFFF7F9F4)
    val inkTarget = if (darkMode) Color(0xFFE7EDE3) else Ink
    val mutedTarget = if (darkMode) Color(0xFFA8B2A3) else Muted
    val background by animateColorAsState(backgroundTarget, animationSpec = androidx.compose.animation.core.tween(160), label = "theme_background")
    val surface by animateColorAsState(surfaceTarget, animationSpec = androidx.compose.animation.core.tween(160), label = "theme_surface")
    val ink by animateColorAsState(inkTarget, animationSpec = androidx.compose.animation.core.tween(160), label = "theme_text")
    val muted by animateColorAsState(mutedTarget, animationSpec = androidx.compose.animation.core.tween(160), label = "theme_muted")

    MaterialTheme(colorScheme = if (darkMode) darkColorScheme(
        primary = Color(0xFF9AB77D), onPrimary = Color(0xFF182313),
        secondary = Gold, background = background, surface = surface,
        onSurface = ink, onBackground = ink
    ) else lightColorScheme(
        primary = Forest, onPrimary = Color.White, secondary = Gold,
        background = background, surface = surface, onSurface = ink
    ), typography = VidadTypography) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = IranSansX)
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = true,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = surface,
                        drawerShape = RoundedCornerShape(topStart = 25.dp, bottomStart = 25.dp)
                    ) {
                        VidadDrawer(
                            darkMode = darkMode,
                            onNavigate = { destination ->
                                when (destination) {
                                    "account" -> screen = "account"
                                    "recent" -> screen = "recent"
                                    "saved" -> screen = "saved"
                                    "faq" -> screen = "faq"
                                    "feedback" -> screen = "feedback"
                                    "contact" -> screen = "contact"
                                    "about" -> screen = "about"
                                }
                                selectedLaw = null
                                category = null
                                query = ""
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            ) {
                Surface(Modifier.fillMaxSize(), color = background) {
                    if (showSplash) {
                        StartupSplash()
                    } else Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            AnimatedContent(
                                targetState = selectedLaw?.title ?: screen,
                                transitionSpec = {
                                    (fadeIn(animationSpec = androidx.compose.animation.core.tween(130)) + slideInHorizontally(animationSpec = androidx.compose.animation.core.spring(dampingRatio = .86f, stiffness = 520f), initialOffsetX = { it / 14 }) + scaleIn(initialScale = .965f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .82f, stiffness = 520f)))
                                        .togetherWith(fadeOut(animationSpec = androidx.compose.animation.core.tween(100)) + slideOutHorizontally(animationSpec = androidx.compose.animation.core.tween(110), targetOffsetX = { -it / 18 }) + scaleOut(targetScale = 1.012f, animationSpec = androidx.compose.animation.core.tween(110)))
                                },
                                label = "vidad_screen_transition"
                            ) {
                            when {
                                selectedLaw != null -> LawDetail(
                                    selectedLaw!!, selectedLaw!!.title in saved,
                                    onBack = { selectedLaw = null },
                                    onSave = {
                                        val title = selectedLaw!!.title
                                        saved = if (title in saved) saved - title else saved + title
                                        preferences.edit().putStringSet("saved_laws", saved).apply()
                                    }
                                )
                                screen == "home" -> HomeScreen(
                                    darkMode = darkMode,
                                    onMenu = { scope.launch { drawerState.open() } },
                                    onToggleTheme = {
                                        darkMode = !darkMode
                                        preferences.edit().putBoolean("dark_mode", darkMode).apply()
                                    },
                                    onBank = { screen = "bank"; category = null; query = "" },
                                    onModule = { screen = it },
                                    onWebsites = { screen = "websites" }
                                )
                                screen == "websites" -> WebsiteDirectoryScreen()
                                screen == "profile" -> ProfileScreen(onNavigate = { screen = it })
                                screen in setOf("account", "faq", "feedback", "contact", "about") -> ProfileUtilityScreen(screen = screen, onBack = { screen = "profile" })
                                screen == "recent" -> RecentLawsScreen(titles = recentTitles, onBack = { screen = "profile" }, onOpen = { title -> selectedLaw = laws.firstOrNull { it.title == title } })
                                screen == "module_section" -> ModuleSectionScreen(module = activeModule, section = activeModuleSection, onBack = { screen = activeModule })
                                screen == "legal_figures" -> ModuleScreen(screen = "legal_figures", onBack = { screen = "home"; figureCategory = null }, onFigureCategory = { figureCategory = it; screen = "legal_figures_select" })
                                screen == "legal_figures_select" -> LegalFiguresSelectionScreen(category = figureCategory.orEmpty(), onBack = { screen = "legal_figures"; figureCategory = null })
                                screen == "bank" || screen == "saved" -> BankScreen(
                                    query = query,
                                    onQuery = { query = it },
                                    category = category,
                                    onCategory = { category = it },
                                    showSavedOnly = screen == "saved",
                                    saved = saved,
                                    onSave = { law -> saved = if (law.title in saved) saved - law.title else saved + law.title; preferences.edit().putStringSet("saved_laws", saved).apply() },
                                    onOpen = { law -> selectedLaw = law; recentTitles = (listOf(law.title) + recentTitles.filterNot { it == law.title }).take(20); preferences.edit().putString("recent_laws", recentTitles.joinToString("|")).apply() },
                                    onBack = { screen = "home"; category = null; query = "" }
                                )
                                else -> ModuleScreen(screen = screen, onBack = { screen = "home" }, onSection = { section -> activeModule = screen; activeModuleSection = section; screen = "module_section" })
                            }
                            }
                        }
                        if (selectedLaw == null) MainNavigationBar(
                            current = if (screen == "legal_figures_select") "legal_figures" else screen,
                            darkMode = darkMode,
                            onSelect = { screen = it; category = null; query = "" }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VidadDrawer(darkMode: Boolean, onNavigate: (String) -> Unit) {
    val entries = listOf(
        Triple("account", "حساب کاربری", Icons.Default.AccountCircle),
        Triple("recent", "مطالعات اخیر", Icons.Default.History),
        Triple("saved", "نشان‌شده‌ها", Icons.Default.Bookmarks),
        Triple("faq", "سوالات متداول", Icons.Default.HelpOutline),
        Triple("feedback", "انتقادات و پیشنهادات", Icons.Default.Feedback),
        Triple("contact", "ارتباط با ما", Icons.Default.ContactSupport),
        Triple("about", "درباره ما", Icons.Default.Info)
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(Color(0xFFE6EEDF), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AccountBalance, null, tint = Forest, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("ویداد", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
        Spacer(Modifier.height(10.dp))
        entries.forEach { (route, label, icon) ->
            NavigationDrawerItem(
                label = { Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                selected = false,
                onClick = { onNavigate(route) },
                icon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                shape = RoundedCornerShape(15.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedIconColor = MaterialTheme.colorScheme.primary
                )
            )
        }
        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Devices,
                contentDescription = "نسخه اپلیکیشن",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                "نسخه اپلیکیشن",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.weight(1f))
            Text(
                "0.1.0",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MainNavigationBar(current: String, darkMode: Boolean, onSelect: (String) -> Unit) {
    val routes = listOf(
        Triple("legal_figures", "مشاهیر", Icons.Default.Gavel),
        Triple("home", "خانه", Icons.Default.Home),
        Triple("profile", "پروفایل", Icons.Default.Person)
    )
    val selectedIndex = routes.indexOfFirst { it.first == current }.let { if (it < 0) 1 else it }
    val indicatorColor = if (darkMode) Color.White else Forest
    val barColor = if (darkMode) Color(0xFF2D3C2D).copy(alpha = .82f) else Color.White.copy(alpha = .78f)
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 5.dp, bottom = 12.dp)
            .height(70.dp)
            .shadow(16.dp, RoundedCornerShape(50), clip = false)
            .background(barColor, RoundedCornerShape(50))
    ) {
        val segment = maxWidth / 3
        val targetX = segment * (2 - selectedIndex) + (segment - 52.dp) / 2
        val animatedX by animateDpAsState(targetX, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .78f, stiffness = 900f), label = "glass_nav_indicator")
        Box(
            Modifier.offset(x = animatedX, y = 9.dp).size(52.dp)
                .background(indicatorColor, CircleShape)
        )
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            routes.forEachIndexed { index, (route, label, icon) ->
                val selected = selectedIndex == index
                val iconTint by animateColorAsState(
                    if (selected) (if (darkMode) ForestDark else Color.White) else (if (darkMode) Color.White.copy(alpha = .78f) else Forest.copy(alpha = .78f)),
                    animationSpec = androidx.compose.animation.core.tween(110), label = "nav_icon_tint"
                )
                Box(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(route) }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(if (selected) 26.dp else 23.dp))
                        if (route != "home") Text(label, color = if (selected) (if (darkMode) ForestDark else Forest) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(onNavigate: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("vidad_profile", android.content.Context.MODE_PRIVATE) }
    var firstName by remember { mutableStateOf(prefs.getString("first_name", "").orEmpty()) }
    var lastName by remember { mutableStateOf(prefs.getString("last_name", "").orEmpty()) }
    var phone by remember { mutableStateOf(prefs.getString("phone", "").orEmpty()) }
    var email by remember { mutableStateOf(prefs.getString("email", "").orEmpty()) }
    var photoUri by remember { mutableStateOf(prefs.getString("photo_uri", "").orEmpty()) }
    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
            prefs.edit().putString("photo_uri", photoUri).apply()
        }
    }
    val entries = listOf(
        Triple("account", "حساب کاربری", Icons.Default.AccountCircle),
        Triple("recent", "مطالعات اخیر", Icons.Default.History),
        Triple("saved", "نشان‌شده‌ها", Icons.Default.Bookmarks),
        Triple("faq", "سؤالات متداول", Icons.Default.HelpOutline),
        Triple("feedback", "انتقادات و پیشنهادات", Icons.Default.Feedback),
        Triple("contact", "ارتباط با ما", Icons.Default.ContactSupport),
        Triple("about", "درباره ما", Icons.Default.Info)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(if (firstName.isBlank() && lastName.isBlank()) "نام و نام خانوادگی" else "$firstName $lastName".trim(), color = MaterialTheme.colorScheme.onSurface, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(phone.ifBlank { email.ifBlank { "اطلاعات تماس ثبت نشده" } }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Box(Modifier.size(76.dp).clickable { photoPicker.launch("image/*") }.background(MaterialTheme.colorScheme.primary.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                    if (photoUri.isNotBlank()) AsyncImage(model = Uri.parse(photoUri), contentDescription = "تصویر پروفایل", modifier = Modifier.fillMaxSize())
                    else Icon(Icons.Default.AddAPhoto, "انتخاب تصویر پروفایل", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("اطلاعات پروفایل", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    OutlinedTextField(firstName, { firstName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نام") }, singleLine = true)
                    OutlinedTextField(lastName, { lastName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نام خانوادگی") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("شماره تماس") }, singleLine = true)
                    OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ایمیل") }, singleLine = true)
                    Button(onClick = {
                        prefs.edit().putString("first_name", firstName).putString("last_name", lastName)
                            .putString("phone", phone).putString("email", email).apply()
                        Toast.makeText(context, "اطلاعات پروفایل ذخیره شد", Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره اطلاعات") }
                }
            }
        }
        item { SectionHeading("دسترسی‌های پروفایل", "همه گزینه‌های منوی قبلی در این بخش") }
        items(entries.chunked(2)) { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (route, label, icon) ->
                    Card(onClick = { onNavigate(route) }, modifier = Modifier.weight(1f).height(112.dp), shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                        Column(Modifier.fillMaxSize().padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Box(Modifier.size(58.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = .10f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileUtilityScreen(screen: String, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val title = when (screen) {
        "account" -> "حساب کاربری"
        "faq" -> "سؤالات متداول"
        "feedback" -> "انتقادات و پیشنهادات"
        "contact" -> "ارتباط با ویداد"
        else -> "درباره ویداد"
    }
    val lines = when (screen) {
        "account" -> listOf("اطلاعات پروفایل در حال حاضر فقط روی همین دستگاه ذخیره می‌شود.", "ورود کاربری، همگام‌سازی ابری و حساب چنددستگاهی در این نسخه پیاده‌سازی نشده است.")
        "faq" -> listOf("متن قوانین: فقط مواردی که متن کامل و قابل تطبیق دارند باید به‌عنوان متن داخلی نمایش داده شوند.", "نشان‌شده‌ها: ذخیره محلی روی همین دستگاه انجام می‌شود.", "منابع بیرونی: برای اسنادی که متن کامل آن‌ها در برنامه نیست، پیوند منبع نمایش داده می‌شود.", "آیا بانک قوانین کامل است؟ خیر؛ وضعیت تکمیل هر سند باید در صفحه همان سند بررسی شود.")
        "feedback" -> listOf("برای ارسال پیشنهاد یا گزارش خطا، کانال رسمی ویداد را باز کن و پیام خود را ارسال کن.", "در گزارش خطا، مدل گوشی، نسخه اندروید و مراحل بازتولید خطا را بنویس.")
        "contact" -> listOf("کانال رسمی ویداد: @vidadlaw", "ارتباط از طریق تلگرام انجام می‌شود.")
        else -> listOf("ویداد، پایگاه تخصصی حقوق عمومی ایران است.", "این برنامه برای دسترسی ساختاریافته به قوانین، منابع حقوقی و محتوای پژوهشی طراحی شده است.", "محتوای فاقد منبع معتبر نباید به‌عنوان متن رسمی یا قطعی ارائه شود.")
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.Info, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(23.dp))
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(lines) { line ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(line, modifier = Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, lineHeight = 22.sp, textAlign = TextAlign.End)
                }
            }
            if (screen == "contact" || screen == "feedback") {
                item {
                    Button(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/vidadlaw"))) }
                            .onFailure { Toast.makeText(context, "بازکردن تلگرام ممکن نشد", Toast.LENGTH_SHORT).show() }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Send, null)
                        Spacer(Modifier.width(8.dp))
                        Text("بازکردن کانال ویداد")
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentLawsScreen(titles: List<String>, onBack: () -> Unit, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text("مطالعات اخیر", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.History, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(23.dp))
        }
        if (titles.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(titles) { title ->
                    Card(onClick = { onOpen(title) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.weight(1f))
                            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleScreen(screen: String, onBack: () -> Unit, onFigureCategory: (String) -> Unit = {}, onSection: (String) -> Unit = {}) {
    val title = when (screen) {
        "notes" -> "جزوات"
        "library" -> "کتابخانه"
        "precedents" -> "آراء وحدت رویه"
        "opinions" -> "نظریات مشورتی"
        "sessions" -> "نشست‌های قضایی"
        "terminology" -> "ترمینولوژی حقوقی"
        "calculators" -> "محاسبات حقوقی"
        "lawyer" -> "دستیار وکیل"
        "references" -> "مراجع حقوقی"
        "exam_resources" -> "منابع آزمونی"
        "exam_questions" -> "سؤالات آزمونی"
        "experts" -> "وکلا و کارشناسان"
        "legal_figures" -> "مشاهیر حقوقی"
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
        "references" -> "درگاه‌های رسمی و پژوهشی برای بررسی قوانین و اطلاعات حقوقی"
        "exam_resources" -> "منابع و مراجع مطالعه برای آزمون‌های حقوقی"
        "exam_questions" -> "آرشیو پرسش‌های آزمون‌های حقوقی"
        "experts" -> "مسیرهای بررسی و یافتن وکیل و کارشناس رسمی"
        "legal_figures" -> "چهره‌های اثرگذار در اندیشه و دانش حقوقی"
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
        "references" -> listOf("مراجع رسمی قوانین", "مراجع قضایی و آرای منتشرشده", "مراجع پژوهشی و تخصصی")
        "exam_resources" -> listOf("منابع آزمون وکالت", "منابع آزمون قضاوت", "منابع کارشناسی ارشد و دکتری")
        "exam_questions" -> listOf("سؤالات آزمون وکالت", "سؤالات آزمون قضاوت", "سؤالات آزمون کارشناسی ارشد")
        "experts" -> listOf("وکلای دادگستری", "کارشناسان رسمی", "بررسی صلاحیت و پروانه")
        "legal_figures" -> emptyList()
        else -> emptyList()
    }
    if (screen == "legal_figures") {
        LegalFiguresCategoriesScreen(onSelect = onFigureCategory)
        return
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("ویداد | فضای اختصاصی این بخش", color = Color.White.copy(alpha = .7f), fontSize = 11.sp)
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
                        onClick = { onSection(section) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.weight(1f))
                            Text(section, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                    Icon(Icons.Default.Inventory2, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                    Text("وضعیت داده‌های این بخش", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(when (screen) { "precedents" -> "رکوردهای موجود در فهرست آراء نمایش داده می‌شوند؛ این مجموعه هنوز جامع نیست و متن‌ها نیازمند تطبیق با منبع رسمی‌اند."; "references" -> "فهرست مراجع در زیر‌بخش‌های مربوط در دسترس است؛ برای استناد، نسخه منتشرشده در روزنامه رسمی یا پایگاه ملی قوانین را ملاک قرار بده."; else -> "برای این بخش هنوز مجموعه‌داده کامل و قابل استناد در مخزن ثبت نشده است؛ تا زمان ورود منبع معتبر، محتوای ساختگی نمایش داده نمی‌شود." }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}


@Composable
private fun ModuleSectionScreen(module: String, section: String, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isPrecedents = module == "precedents"
    val isTerminology = module == "terminology"
    val isReferences = module == "references"
    val records = remember { if (isPrecedents) readUnityPrecedents(context) else emptyList() }
    data class Term(val title: String, val article: String, val definition: String, val source: String)
    val terms = listOf(
        Term("جرم", "ماده ۲ قانون مجازات اسلامی ۱۳۹۲", "هر رفتاری اعم از فعل یا ترک فعل که در قانون برای آن مجازات تعیین شده است جرم محسوب می‌شود.", "https://lawlex.ir/laws/mojazat/2"),
        Term("کارگر", "ماده ۲ قانون کار", "کارگر از لحاظ این قانون کسی است که به هر عنوان در مقابل دریافت حق‌السعی اعم از مزد، حقوق، سهم سود و سایر مزایا به درخواست کارفرما کار می‌کند.", "https://lawlex.ir/laws/kar/2"),
        Term("کارفرما", "ماده ۳ قانون کار", "کارفرما شخصی است حقیقی یا حقوقی که کارگر به درخواست و به حساب او در مقابل دریافت حق‌السعی کار می‌کند.", "https://lawlex.ir/laws/kar/3"),
        Term("تاجر", "ماده ۱ قانون تجارت", "تاجر کسی است که شغل معمولی خود را معاملات تجارتی قرار بدهد.", "https://lawlex.ir/laws/tejarat/1"),
        Term("عقد", "ماده ۱۸۳ قانون مدنی", "عقد عبارت است از اینکه یک یا چند نفر در مقابل یک یا چند نفر دیگر تعهد بر امری نمایند و مورد قبول آنها باشد.", "https://lawlex.ir/laws/madani/183"),
        Term("عقد لازم", "ماده ۱۸۵ قانون مدنی", "عقد لازم آن است که هیچ یک از طرفین معامله حق فسخ آن را نداشته باشد مگر در موارد معینه.", "https://lawlex.ir/laws/madani/185")
    )
    data class Reference(val name: String, val description: String, val url: String, val kind: String)
    val references = listOf(
        Reference("سامانه ملی قوانین و مقررات", "جست‌وجو و بررسی متن قوانین و مقررات کشور", "https://qavanin.ir/", "مرجع رسمی"),
        Reference("روزنامه رسمی جمهوری اسلامی ایران", "انتشار قوانین، مقررات و آگهی‌های رسمی؛ نشانی جدید سامانه", "https://rrk.ir/ords/r/rrs/rrs-front/home", "مرجع رسمی"),
        Reference("پایگاه ملی اطلاع‌رسانی قوانین و مقررات", "دسترسی به مجموعه قوانین و مقررات و اطلاعات تنقیحی", "https://dotic.ir/", "مرجع رسمی"),
        Reference("مرکز پژوهش‌های مجلس شورای اسلامی", "گزارش‌ها، پژوهش‌ها و اسناد تقنینی", "https://rc.majlis.ir/", "مرجع پژوهشی"),
        Reference("سامانه ملی آرای قضایی", "جست‌وجوی آرای منتشرشده قضایی", "https://ara.jri.ac.ir/", "پایگاه قضایی"),
        Reference("بانک مرکزی جمهوری اسلامی ایران", "اطلاعیه‌ها، مقررات پولی و بانکی و داده‌های رسمی", "https://www.cbi.ir/", "مرجع رسمی"),
        Reference("سازمان امور مالیاتی کشور", "قوانین و مقررات مالیاتی", "https://inta.tax.gov.ir/Pages/Action/LawsIndex/1", "مرجع رسمی")
    )
    var query by remember { mutableStateOf("") }
    val prefs = remember { context.getSharedPreferences("vidad_precedent_saves", android.content.Context.MODE_PRIVATE) }
    var savedNumbers by remember { mutableStateOf(prefs.getStringSet("numbers", emptySet()).orEmpty().toSet()) }
    val showSaved = section == "آرای نشان‌شده"
    val filtered = records.filter { record ->
        (!showSaved || record.number.toString() in savedNumbers) &&
            (query.isBlank() || record.number.toString().contains(query.trim()) ||
                record.subject.contains(query.trim(), true) || record.text.contains(query.trim(), true))
    }
    val filteredTerms = terms.filter { query.isBlank() || it.title.contains(query.trim(), true) || it.definition.contains(query.trim(), true) || it.article.contains(query.trim(), true) }
    val visibleReferences = when {
        section.contains("قوانین") -> references.take(3)
        section.contains("قضایی") -> references.filter { it.name.contains("قضایی") }
        else -> references.drop(3)
    }
    var coinCount by remember { mutableStateOf("") }
    var coinPrice by remember { mutableStateOf("") }
    var computedAmount by remember { mutableStateOf<Long?>(null) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(section, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    when { isPrecedents -> "آراء وحدت رویه دیوان عالی کشور"; isTerminology -> "واژه‌نامه مستند به مواد قانونی"; isReferences -> "درگاه‌های حقوقی و مراجع قابل مراجعه"; else -> "ویداد | ابزار کاربردی" },
                    color = Color.White.copy(alpha = .72f), fontSize = 11.sp
                )
            }
            Icon(Icons.Default.FolderOpen, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(24.dp))
        }
        when {
            isPrecedents -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { SearchBox(query, { query = it }) }
                item {
                    Text("در این نسخه " + records.size + " رأی ثبت شده است. وضعیت هر رکورد کنار متن مشخص شده؛ نسخه ثانویه را با متن رسمی اشتباه نگیر.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
                if (filtered.isEmpty()) item { EmptyState() }
                items(filtered) { record ->
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    val key = record.number.toString()
                                    savedNumbers = if (key in savedNumbers) savedNumbers - key else savedNumbers + key
                                    prefs.edit().putStringSet("numbers", savedNumbers).apply()
                                }) {
                                    Icon(if (record.number.toString() in savedNumbers) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "نشان‌کردن رأی", tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("رأی وحدت رویه شماره " + record.number, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(record.date + "  •  " + record.subject, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(record.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, lineHeight = 24.sp, textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth())
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (record.verificationStatus == "verified_official_text") "متن رسمی تطبیق‌شده" else "کپی ثانویه؛ تأیید رسمی نشده", color = if (record.verificationStatus == "verified_official_text") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(record.sourceUrl))) }
                                        .onFailure { Toast.makeText(context, "بازکردن منبع ممکن نشد", Toast.LENGTH_SHORT).show() }
                                }) { Text("مشاهده منبع") }
                            }
                        }
                    }
                }
            }
            isTerminology -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                item { SearchBox(query, { query = it }) }
                item { Text("تعریف‌ها از متن مواد قانونی نقل شده‌اند؛ توضیح تفسیری یا نظر شخصی به آن‌ها اضافه نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
                if (filteredTerms.isEmpty()) item { EmptyState() }
                items(filteredTerms) { term ->
                    Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp), horizontalAlignment = Alignment.End) {
                            Text(term.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(term.article, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(term.definition, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, lineHeight = 23.sp, textAlign = TextAlign.Justify)
                            TextButton(onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(term.source))) }
                                    .onFailure { Toast.makeText(context, "بازکردن منبع ممکن نشد", Toast.LENGTH_SHORT).show() }
                            }) { Text("مشاهده متن ماده در منبع") }
                        }
                    }
                }
            }
            isReferences -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("برای استناد نهایی، متن منتشرشده در روزنامه رسمی یا پایگاه ملی قوانین را ملاک قرار بده. بعضی درگاه‌ها پژوهشی یا تجمیعی‌اند.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 19.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
                items(visibleReferences) { reference ->
                    Card(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reference.url))) }
                            .onFailure { Toast.makeText(context, "بازکردن مرجع ممکن نشد", Toast.LENGTH_SHORT).show() }
                    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(reference.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(reference.kind, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(reference.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.End)
                            Text(reference.url, color = MaterialTheme.colorScheme.tertiary, fontSize = 10.sp)
                        }
                    }
                }
            }
            module == "calculators" && section == "محاسبه مهریه" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.End) {
                Text("محاسبه مبلغ سکه مهریه", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("تعداد سکه و قیمت هر سکه را خودت وارد کن. برنامه نرخ بازار را دریافت نمی‌کند؛ خروجی فقط حاصل ضرب ورودی‌هاست و جایگزین ارزیابی اجرای حکم یا هزینه‌های قانونی نیست.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 21.sp, textAlign = TextAlign.End)
                OutlinedTextField(value = coinCount, onValueChange = { coinCount = it.filter { character -> character.isDigit() }; computedAmount = null }, modifier = Modifier.fillMaxWidth(), label = { Text("تعداد سکه") }, singleLine = true)
                OutlinedTextField(value = coinPrice, onValueChange = { coinPrice = it.filter(Char::isDigit); computedAmount = null }, modifier = Modifier.fillMaxWidth(), label = { Text("قیمت هر سکه به تومان") }, singleLine = true)
                Button(onClick = {
                    val count = parseLocalizedLong(coinCount)
                    val price = parseLocalizedLong(coinPrice)
                    computedAmount = if (count != null && price != null && count >= 0 && price >= 0 && (count == 0L || price <= Long.MAX_VALUE / count)) count * price else null
                }, modifier = Modifier.fillMaxWidth()) { Text("محاسبه") }
                if (coinCount.isNotBlank() && coinPrice.isNotBlank() && computedAmount == null) {
                    Text("ورودی‌ها معتبر نیستند یا حاصل از محدوده عددی خارج شده است.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
                computedAmount?.let { amount ->
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.End) {
                            Text("حاصل محاسبه", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Text(amount.toString() + " تومان", color = MaterialTheme.colorScheme.primary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            else -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Inventory2, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(14.dp))
                Text(section, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("برای این زیر‌بخش هنوز داده کامل و مستند در برنامه وجود ندارد. این مسیر اکنون باز و قابل دسترسی است، اما برای جلوگیری از نمایش اطلاعات حدسی، محتوای ساختگی درج نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun StartupSplash() {
    Column(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF142515), Forest, Color(0xFF557A39)))).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(150.dp).background(Color.White.copy(alpha = .10f), RoundedCornerShape(42.dp)), contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.vidad_app_icon), contentDescription = "نشان قانون با ویداد", modifier = Modifier.size(124.dp))
        }
        Spacer(Modifier.height(25.dp))
        Text("قانون با ویداد", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(7.dp))
        Text("پایگاه تخصصی حقوق عمومی ایران", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(30.dp))
        CircularProgressIndicator(color = Gold, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun LegalFiguresCategoriesScreen(onSelect: (String) -> Unit) {
    val categories = listOf(
        Triple("فقها و حقوقدانان ایرانی", "فقها، استادان و چهره‌های اثرگذار", Icons.Default.AccountBalance),
        Triple("اندیشمندان حقوق عمومی", "نظریه‌پردازان دولت و حقوق عمومی", Icons.Default.Policy),
        Triple("حقوقدانان معاصر", "چهره‌های برجسته حقوقی معاصر", Icons.Default.Gavel)
    )
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(48.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("مشاهیر حقوقی", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("دسته‌بندی چهره‌های اثرگذار حقوق", color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
            }
            Icon(Icons.Default.Groups, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(25.dp))
        }
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            items(categories) { (title, subtitle, icon) ->
                Card(onClick = { onSelect(title) }, modifier = Modifier.fillMaxWidth().aspectRatio(1f), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)) {
                    Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.size(72.dp).background(Brush.linearGradient(listOf(Forest.copy(alpha = .15f), Gold.copy(alpha = .12f))), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(39.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(5.dp))
                        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalFiguresSelectionScreen(category: String, onBack: () -> Unit) {
    data class Figure(val name: String, val field: String, val summary: String, val source: String)
    val figures = when (category) {
        "فقها و حقوقدانان ایرانی" -> listOf(
            Figure("ابوالقاسم گرجی", "پژوهشگر فقه و مبانی حقوق اسلامی", "استاد و پژوهشگر دانشگاه تهران؛ از آثار شناخته‌شده او پژوهش در تاریخ فقه و اصول است.", "https://wikijoo.ir/index.php/گرجی،_ابوالقاسم"),
            Figure("سید محمد هاشمی", "حقوق‌دان و استاد حقوق عمومی", "استاد تمام بازنشسته دانشگاه شهید بهشتی و مؤلف آثار مهم در حقوق اساسی و حقوق بشر.", "https://www.ekhtebar.ir/درگذشت-دکتر-سیدمحمد-هاشمی،-استاد-برجس/")
        )
        "اندیشمندان حقوق عمومی" -> listOf(
            Figure("سید محمد هاشمی", "حقوق عمومی و حقوق اساسی", "از چهره‌های اثرگذار آموزش و پژوهش حقوق عمومی در ایران؛ آثار او بر حقوق اساسی و آزادی‌های عمومی متمرکز است.", "https://www.ekhtebar.ir/درگذشت-دکتر-سیدمحمد-هاشمی،-استاد-برجس/"),
            Figure("علی‌اکبر گرجی آذریانی", "حقوق اساسی و حقوق عمومی", "استاد حقوق و فعال علمی در حوزه حقوق اساسی؛ اطلاعات حرفه‌ای و پژوهشی او در انجمن علمی حقوق اساسی ایران منتشر شده است.", "https://iacl.ir/about/head/")
        )
        else -> listOf(
            Figure("ناصر کاتوزیان", "حقوق مدنی و فلسفه حقوق", "استاد ممتاز دانشکده حقوق دانشگاه تهران و از نویسندگان اثرگذار حقوق مدنی و فلسفه حقوق در ایران.", "https://rahmdellaw.com/nodes/naser-katuzian")
        )
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("مشاهیر حقوقی", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(category, color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
            }
            Icon(Icons.Default.Groups, null, tint = Gold, modifier = Modifier.padding(horizontal = 12.dp).size(25.dp))
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(figures) { figure ->
                Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
                        Text(figure.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text(figure.field, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(figure.summary, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 21.sp, textAlign = TextAlign.End)
                        val context = androidx.compose.ui.platform.LocalContext.current
                        TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(figure.source))) } }) { Text("مشاهده منبع") }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    darkMode: Boolean,
    onMenu: () -> Unit,
    onToggleTheme: () -> Unit,
    onBank: () -> Unit,
    onModule: (String) -> Unit,
    onWebsites: () -> Unit
) {
    var showAll by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val tiles = listOf(
        HomeTileData("بانک قانون", Icons.Default.Gavel, Color(0xFF47734A), "bank"),
        HomeTileData("آراء وحدت رویه", Icons.Default.AccountBalance, Color(0xFF526D91), "precedents"),
        HomeTileData("نظریات مشورتی", Icons.Default.Forum, Color(0xFF8A6949), "opinions"),
        HomeTileData("ترمینولوژی", Icons.Default.Translate, Color(0xFF80659A), "terminology"),
        HomeTileData("کتابخانه", Icons.Default.LocalLibrary, Color(0xFF397E83), "library"),
        HomeTileData("جزوات", Icons.Default.Description, Color(0xFF9A7047), "notes"),
        HomeTileData("منابع آزمونی", Icons.Default.MenuBook, Color(0xFF557B9B), "exam_resources"),
        HomeTileData("سوالات آزمونی", Icons.Default.Quiz, Color(0xFF9A5E69), "exam_questions"),
        HomeTileData("دستیار حقوقی", Icons.Default.WorkspacePremium, Color(0xFF6D7E43), "lawyer"),
        HomeTileData("ماشین‌حساب حقوقی", Icons.Default.Calculate, Color(0xFF4F7890), "calculators"),
        HomeTileData("مراجع حقوقی", Icons.Default.AccountBalanceWallet, Color(0xFF806A54), "references"),
        HomeTileData("وکلا و کارشناسان", Icons.Default.Groups, Color(0xFF8B6680), "experts")
    )
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleTheme) {
                AnimatedContent(
                    targetState = darkMode,
                    transitionSpec = {
                        (fadeIn(animationSpec = androidx.compose.animation.core.tween(120)) +
                            scaleIn(initialScale = 0.72f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .58f, stiffness = 760f)))
                            .togetherWith(fadeOut(animationSpec = androidx.compose.animation.core.tween(90)))
                    },
                    label = "theme_toggle_icon"
                ) { isDark ->
                    Icon(
                        if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDark) "حالت روز" else "حالت شب",
                        tint = if (isDark) Color(0xFFE8C75A) else Color(0xFF365D28),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("ویداد", color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Image(
                    painter = painterResource(id = R.drawable.vidad_app_icon),
                    contentDescription = "نشان ویداد",
                    modifier = Modifier.size(46.dp)
                )
            }
            IconButton(onClick = onMenu) { Icon(Icons.Default.Menu, contentDescription = "منوی برنامه", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp)) }
            Spacer(Modifier.weight(1f))
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 13.dp, end = 13.dp, top = 10.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(ForestDark, Forest, Color(0xFF355B25))),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 17.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.vidad_app_icon),
                        contentDescription = "نشان رسمی ویداد",
                        modifier = Modifier.size(92.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("ویداد", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("پایگاه تخصصی حقوق عمومی ایران", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                        Text("دانش حقوقی، فراتر از متن قانون", color = Color.White.copy(alpha = .84f), fontSize = 11.sp, textAlign = TextAlign.End)
                    }
                }
            }
            item {
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().height(
                        136.dp * (if (showAll) (tiles.size + 2) / 3 else 1) +
                            10.dp * ((if (showAll) (tiles.size + 2) / 3 else 1) - 1) +
                            18.dp
                    ),
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(if (showAll) tiles else tiles.take(3)) { tile ->
                        NeumorphicHomeTile(tile = tile, darkMode = darkMode) {
                            if (tile.route == "bank") onBank() else onModule(tile.route)
                        }
                    }
                }
            }
            item {
                TextButton(
                    onClick = { showAll = !showAll },
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 8.dp)
                ) {
                    Icon(if (showAll) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                    Spacer(Modifier.width(5.dp))
                    Text(if (showAll) "نمایش کمتر" else "نمایش بیشتر", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("سایت‌های حقوقی", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 1.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(legalWebsites) { site ->
                        LegalWebsiteTile(site, compact = true) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.url)))
                        }
                    }
                    item { WebsiteMoreTile(onClick = onWebsites) }
                }
            }
        }
    }
}

private data class LegalWebsite(val name: String, val url: String, val domain: String, val mark: String)

private val legalWebsites = listOf(
    LegalWebsite("سامانه ملی قوانین", "https://qavanin.ir", "qavanin.ir", "ق"),
    LegalWebsite("پایگاه ملی قوانین", "https://dotic.ir", "dotic.ir", "د"),
    LegalWebsite("روزنامه رسمی", "https://rrk.ir", "rrk.ir", "ر"),
    LegalWebsite("سامانه ملی آرای قضایی", "https://ara.jri.ac.ir", "ara.jri.ac.ir", "آ"),
    LegalWebsite("مرکز پژوهش‌های مجلس", "https://rc.majlis.ir/fa", "rc.majlis.ir", "م"),
    LegalWebsite("درگاه خدمات قضایی", "https://adliran.ir", "adliran.ir", "ث"),
    LegalWebsite("پایگاه اطلاعات علمی SID", "https://sid.ir", "sid.ir", "س"),
    LegalWebsite("نورمگز", "https://www.noormags.ir", "noormags.ir", "ن"),
    LegalWebsite("مگیران", "https://www.magiran.com", "magiran.com", "م")
)

@Composable
private fun LegalWebsiteTile(site: LegalWebsite, compact: Boolean = false, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = (if (compact) Modifier.width(66.dp) else Modifier.fillMaxWidth()).height(142.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(if (compact) 38.dp else 58.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = .08f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                AsyncImage(model = "https://www.google.com/s2/favicons?domain=" + site.domain + "&sz=128", contentDescription = "لوگوی " + site.name, modifier = Modifier.size(if (compact) 27.dp else 38.dp))
            }
            Text(site.name, color = MaterialTheme.colorScheme.onSurface, fontSize = if (compact) 9.sp else 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = if (compact) 4 else 2, lineHeight = if (compact) 12.sp else 15.sp)
        }
    }
}

@Composable
private fun WebsiteMoreTile(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(66.dp).height(142.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(38.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = .08f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
            }
            Text("مشاهده بیشتر", color = MaterialTheme.colorScheme.onSurface, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 12.sp)
        }
    }
}

@Composable
private fun WebsiteDirectoryScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(9.dp))
            Text("سایت‌های حقوقی", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
        }
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 13.dp, end = 13.dp, top = 5.dp, bottom = 22.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(legalWebsites) { site -> LegalWebsiteTile(site) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.url))) } }
        }
    }
}
private data class HomeTileData(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accent: Color,
    val route: String
)

@Composable
private fun NeumorphicHomeTile(tile: HomeTileData, darkMode: Boolean, onClick: () -> Unit) {
    val tileColor = if (darkMode) Color(0xFF263126) else Color(0xFFF0F4EC)
    val topHighlight = if (darkMode) Color(0xFF354335) else Color(0xFFFFFFFF)
    val bottomShade = if (darkMode) Color(0xFF151D15) else Color(0xFFD5DED0)
    val pressed = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by pressed.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.955f else 1f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .58f, stiffness = 700f), label = "tile_press_scale")
    val elevation by animateDpAsState(if (isPressed) 1.dp else 7.dp, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .72f, stiffness = 650f), label = "tile_elevation")
    val tilt by animateFloatAsState(if (isPressed) -1.2f else 0f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = .62f, stiffness = 800f), label = "tile_press_tilt")

    Card(
        onClick = onClick,
        interactionSource = pressed,
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = tilt }
            .shadow(elevation, RoundedCornerShape(22.dp), clip = false),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (darkMode) Color.White.copy(alpha = .055f) else topHighlight.copy(alpha = .9f)
        ),
        colors = CardDefaults.cardColors(containerColor = tileColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            if (darkMode) Color(0xFF2B382B) else Color(0xFFFAFCF8),
                            tileColor,
                            if (darkMode) Color(0xFF202A20) else Color(0xFFE8EEE4)
                        )
                    )
                )
        ) {
            Box(
                Modifier.align(Alignment.TopStart).padding(9.dp).size(6.dp)
                    .background(tile.accent.copy(alpha = .78f), CircleShape)
            )
            Column(
                Modifier.fillMaxSize().padding(horizontal = 5.dp, vertical = 11.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .size(68.dp)
                        .shadow(5.dp, RoundedCornerShape(18.dp), clip = false)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    if (darkMode) tile.accent.copy(alpha = .30f) else Color.White,
                                    tile.accent.copy(alpha = if (darkMode) .18f else .14f)
                                )
                            ),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        tile.icon,
                        null,
                        tint = if (darkMode) tile.accent.copy(alpha = .98f) else tile.accent,
                        modifier = Modifier.size(42.dp)
                    )
                }
                Text(
                    tile.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    lineHeight = 17.sp
                )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.End) {
            Box(Modifier.size(42.dp).background(Color(0xFFE8EEE2), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Forest, modifier = Modifier.size(22.dp))
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val constitutionText = remember { readConstitutionText(context) }
    val civilCodeSearchText = remember { readStructuredLawSections(context, "laws/civil-code.json").joinToString(" ") { section -> section.articles.joinToString(" ") { article -> "ماده " + article.number + " " + article.text } } }
    val importedLawSearchText = remember { laws.filter { it.assetPath != null }.associate { law -> law.title to readStructuredLawSections(context, law.assetPath!!).joinToString(" ") { section -> section.articles.joinToString(" ") { article -> law.unitLabel + " " + article.number + " " + article.text } } } }
    val visible: List<Law> = laws.filter {
        val searchableText = when (it.title) { "قانون اساسی جمهوری اسلامی ایران" -> constitutionText; "قانون مدنی" -> civilCodeSearchText; else -> importedLawSearchText[it.title] ?: it.fullText }
        (!showSavedOnly || it.title in saved) &&
            (category == null || it.category == category) &&
            (query.isBlank() || it.title.contains(query.trim(), true) ||
                it.description.contains(query.trim(), true) || it.category.contains(query.trim(), true) ||
                searchableText.contains(query.trim(), true))
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("بانک قوانین و اسناد", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("قوانین و اسناد حقوقی بر اساس دسته‌بندی", color = Color.White.copy(alpha = .7f), fontSize = 11.sp)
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
                item { SectionHeading("دسته‌بندی‌های بانک", "برای مشاهده قانون یا سند، یک دسته را انتخاب کن") }
                items(lawCategories) { item -> CategoryCard(item, laws.count { law -> law.category == item.title }) { onCategory(item.title) } }
                item { Text("فهرست اسناد ثبت‌شده در این نسخه: " + laws.size + " عنوان", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
            } else {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(visible.size.toString() + " عنوان", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (showSavedOnly) "نشان‌شده‌های من" else category.orEmpty(), color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (count > 0) count.toString() + " عنوان" else "هنوز سندی ثبت نشده", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            Column(Modifier.weight(3f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(item.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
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
            Text("دانش حقوقی، دسترسی روشن", color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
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
        placeholder = { Text("نام قانون، سند یا موضوع موردنظر...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Forest) },
        trailingIcon = if (value.isNotEmpty()) ({ IconButton(onClick = { onChange("") }) { Icon(Icons.Default.Close, "پاک کردن") } }) else null,
        singleLine = true, shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Forest, unfocusedBorderColor = Line,
            focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LawCard(law: Law, isSaved: Boolean, onOpen: () -> Unit, onSave: () -> Unit) {
    Card(
        onClick = onOpen, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSave, modifier = Modifier.size(34.dp)) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "نشان‌کردن قانون", tint = if (isSaved) Forest else Muted, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(law.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(law.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(law.tag, color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Box(Modifier.size(3.dp).background(Gold, CircleShape))
                    Text(law.category, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
        Icon(Icons.Default.SearchOff, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
        Text("موردی پیدا نشد", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Text("عبارت جست‌وجو یا دسته‌بندی را تغییر بده.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
private fun LawDetail(law: Law, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val displayFullText = remember(law.title) {
        if (law.title == "قانون اساسی جمهوری اسلامی ایران") readConstitutionText(context).ifBlank { law.fullText } else law.fullText
    }
    val lawSections = remember(law.assetPath) { law.assetPath?.let { readStructuredLawSections(context, it) } ?: emptyList() }
    var selectedSection by remember(law.title) { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(ForestDark).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (selectedSection != null) selectedSection = null else onBack() }) { Icon(Icons.Default.ArrowForward, "بازگشت", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text(if (selectedSection == null) "ساختار و متن قانون" else "متن مواد", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.End) {
            item {
                Text(law.category, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(law.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }
            item { HorizontalDivider(color = Line) }
            if (law.assetPath != null && lawSections.isNotEmpty()) {
                val selected = selectedSection
                if (selected == null) {
                    item {
                        Text("بخش‌بندی قانون", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                        Text("برای مشاهده مواد هر بخش، نوار مربوط را انتخاب کن.", color = Muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                    }
                    items(lawSections) { section ->
                        val index = lawSections.indexOf(section)
                        val first = section.articles.firstOrNull()?.number ?: "—"
                        val last = section.articles.lastOrNull()?.number ?: "—"
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)).clickable { selectedSection = index }.padding(horizontal = 15.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ChevronLeft, null, tint = Forest)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(section.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                                Spacer(Modifier.height(5.dp))
                                Text("مواد " + persianDigits(first) + " تا " + persianDigits(last) + " • " + persianDigits(section.articles.size) + " ماده", color = Muted, fontSize = 11.sp, textAlign = TextAlign.End)
                            }
                        }
                    }
                } else {
                    val section = lawSections.getOrNull(selected)
                    if (section != null) {
                        item {
                            TextButton(onClick = { selectedSection = null }, modifier = Modifier.fillMaxWidth()) { Text("بازگشت به فهرست بخش‌ها") }
                            Text(section.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        }
                        items(section.articles) { article ->
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)).padding(14.dp), horizontalAlignment = Alignment.End) {
                                Text(law.unitLabel + " " + persianDigits(article.number), color = Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(7.dp))
                                Text(article.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 27.sp, textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            } else if (displayFullText.isBlank()) {
                item { Text("متن کامل و تطبیق‌شده این سند هنوز به بانک وارد نشده است.", color = MaterialTheme.colorScheme.error, fontSize = 13.sp, lineHeight = 23.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
            } else {
                item { Text(displayFullText, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 27.sp, textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth()) }
            }
            if (law.assetPath?.startsWith("laws/full/") == true) {
                item {
                    HorizontalDivider(color = Line)
                    Text("یادداشت وضعیت متن", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                    Text("این متن از مجموعه داده‌های گردآوری‌شده منتقل شده است. تطبیق ماده‌به‌ماده با متن رسمی روزنامه رسمی و سامانه ملی قوانین و مقررات هنوز انجام نشده؛ برای استناد حقوقی، نسخه رسمی و اصلاحات بعدی باید بررسی شود.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 19.sp, textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth())
                }
            }
            if (!law.sourceNote.isNullOrBlank()) {
                item {
                    HorizontalDivider(color = Line)
                    Text("وضعیت منبع", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                    Text(law.sourceNote.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 19.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }
            if (law.relatedRulings.isNotEmpty()) {
                item { HorizontalDivider(color = Line); Text("آرای وحدت رویه مرتبط", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                items(law.relatedRulings) { ruling ->
                    TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ruling.second))) }.onFailure { Toast.makeText(context, "بازکردن رأی ممکن نشد", Toast.LENGTH_SHORT).show() } }, modifier = Modifier.fillMaxWidth()) { Text(ruling.first, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
                }
            }
            item {
                OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isSaved) "حذف از نشان‌شده‌ها" else "نشان‌کردن قانون", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
