package top.dragonte.wclock

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

// 1. 保持屏幕常亮
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // 2. 隐藏状态栏和导航栏 (全屏沉浸)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        // 设置隐藏模式为：通过手势呼出后会自动再次隐藏
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        setContent {
            EInkCalendarScreen()
        }
    }
}

@Composable
fun EInkCalendarScreen() {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }

    // 每分钟同步一次时间
    LaunchedEffect(Unit) {
        while (true) {
            calendar = Calendar.getInstance()
            val delayMillis = (60 - calendar.get(Calendar.SECOND)) * 1000L
            delay(delayMillis)
        }
    }

    // 格式化工具
    val chineseYear = formatChineseYear(calendar.get(Calendar.YEAR))
    val dateStr = SimpleDateFormat("四月二十日 星期一", Locale.CHINESE).apply {
        // 这里手动模拟草图中的格式，实际可用 SimpleDateFormat("M月d日 EEEE")
    }.format(calendar.time)

    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .border(2.dp, Color.Black, RectangleShape) // 最外层边框
    ) {
        // 1. 年份区
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.5f)
                .border(1.dp, Color.Black),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "${chineseYear}年",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp),
                color = Color.Black
            )
        }

        // 2. 日期和星期区
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f)
                .border(1.dp, Color.Black),
            contentAlignment = Alignment.CenterStart
        ) {
            val displayDate = SimpleDateFormat("M月d日 EEEE", Locale.CHINESE).format(calendar.time)
            Text(
                text = displayDate,
                fontSize = 45.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp),
                color = Color.Black
            )
        }

        // 3. 时间区 (占据最大空间)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(6f)
                .border(1.dp, Color.Black)
                .padding(start = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = timeStr,
                fontSize = 160.sp, // 尽可能大
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        // 4. 备用区 (底部)
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .weight(1f)
//                .border(1.dp, Color.Black),
//            contentAlignment = Alignment.BottomStart
//        ) {
//            Text(
//                text = "备用区",
//                fontSize = 18.sp,
//                modifier = Modifier.padding(8.dp),
//                color = Color.Black
//            )
//        }



    }
}

/**
 * 将年份数字转换为“二〇二六”格式
 */
fun formatChineseYear(year: Int): String {
    val digits = charArrayOf('〇', '一', '二', '三', '四', '五', '六', '七', '八', '九')
    return year.toString().map { digits[it - '0'] }.joinToString("")
}