package my.donation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontStyle
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.preloadFont
import my_donation.app.shared.generated.resources.Res
import my_donation.app.shared.generated.resources.pretendard_regular
import my_donation.app.shared.generated.resources.pretendard_medium
import my_donation.app.shared.generated.resources.pretendard_semibold
import my_donation.app.shared.generated.resources.pretendard_bold

// --- Design tokens (Toss-inspired) ---
private val Blue600 = Color(0xFF3182F6)
private val Blue500 = Color(0xFF4593FC)
private val Blue50 = Color(0xFFE8F3FF)
private val Gray900 = Color(0xFF191F28)
private val Gray700 = Color(0xFF4E5968)
private val Gray500 = Color(0xFF8B95A1)
private val Gray300 = Color(0xFFD1D6DB)
private val Gray200 = Color(0xFFE5E8EB)
private val Gray100 = Color(0xFFF2F4F6)
private val Gray50 = Color(0xFFF9FAFB)
private val White = Color(0xFFFFFFFF)
private val Gold = Color(0xFFFFB800)
private val Silver = Color(0xFFADB5BD)
private val Bronze = Color(0xFFCD7F32)
private val Danger = Color(0xFFE74C3C)

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun rememberPretendardFamily(): FontFamily? {
    val reg = preloadFont(Res.font.pretendard_regular, FontWeight.Normal, FontStyle.Normal)
    val med = preloadFont(Res.font.pretendard_medium, FontWeight.Medium, FontStyle.Normal)
    val sb = preloadFont(Res.font.pretendard_semibold, FontWeight.SemiBold, FontStyle.Normal)
    val bold = preloadFont(Res.font.pretendard_bold, FontWeight.Bold, FontStyle.Normal)
    val r = reg.value; val m = med.value; val s = sb.value; val b = bold.value
    return if (r != null && m != null && s != null && b != null) {
        FontFamily(r, m, s, b)
    } else {
        null
    }
}

@Composable
private fun pretendardTypography(family: FontFamily): Typography {
    val base = Typography()
    fun TextStyle.p() = copy(fontFamily = family)
    return Typography(
        displayLarge = base.displayLarge.p(),
        displayMedium = base.displayMedium.p(),
        displaySmall = base.displaySmall.p(),
        headlineLarge = base.headlineLarge.p(),
        headlineMedium = base.headlineMedium.p(),
        headlineSmall = base.headlineSmall.p(),
        titleLarge = base.titleLarge.p(),
        titleMedium = base.titleMedium.p(),
        titleSmall = base.titleSmall.p(),
        bodyLarge = base.bodyLarge.p(),
        bodyMedium = base.bodyMedium.p(),
        bodySmall = base.bodySmall.p(),
        labelLarge = base.labelLarge.p(),
        labelMedium = base.labelMedium.p(),
        labelSmall = base.labelSmall.p(),
    )
}

@Composable
fun App() {
    val colors = lightColorScheme(
        primary = Blue600,
        background = White,
        surface = White,
        onSurface = Gray900,
    )
    val family = rememberPretendardFamily()
    if (family == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(White),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = Blue600, strokeWidth = 3.dp)
        }
        return
    }
    MaterialTheme(colorScheme = colors, typography = pretendardTypography(family)) {
        DonationApp()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DonationApp() {
    val scope = rememberCoroutineScope()
    val stories = remember { mutableStateListOf<StoryPost>() }
    var loading by remember { mutableStateOf(false) }
    var initialLoaded by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var certifyTarget by remember { mutableStateOf<StoryPost?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    val pageSize = 5
    var visibleCount by remember { mutableStateOf(pageSize) }

    suspend fun refresh() {
        loading = true
        try {
            val fresh = DonationApi.listStories()
            stories.clear()
            stories.addAll(fresh)
            loadError = null
        } catch (t: Throwable) {
            loadError = t.message ?: "알 수 없는 오류"
        } finally {
            loading = false
            initialLoaded = true
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LaunchedEffect(actionError) {
        if (actionError != null) {
            kotlinx.coroutines.delay(4000)
            actionError = null
        }
    }

    Scaffold(containerColor = White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(White),
        ) {
            TopBar(onCreateClick = { showCreate = true })
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wide = maxWidth >= 960.dp
                val medium = maxWidth >= 720.dp
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1100.dp)
                            .fillMaxSize(),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    horizontal = if (medium) 20.dp else 12.dp,
                                    vertical = 20.dp,
                                ),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            HeroStatsCard(stories)
                            ComposerPrompt(onClick = { showCreate = true })
                            actionError?.let { ActionErrorChip(it) }
                            FeedSectionHeader(count = stories.size, loading = loading)
                            if (initialLoaded && loadError != null && stories.isEmpty()) {
                                ServerUnreachableCard(
                                    message = loadError!!,
                                    onRetry = { scope.launch { refresh() } },
                                )
                            } else {
                                val shown = stories.take(visibleCount)
                                shown.forEach { story ->
                                    StoryCard(
                                        story = story,
                                        onCertifyClick = { certifyTarget = story },
                                        onCopyAccount = { copyToClipboard(story.accountInfo) },
                                    )
                                }
                                if (stories.size > visibleCount) {
                                    LoadMoreButton(
                                        remaining = stories.size - visibleCount,
                                        onClick = {
                                            visibleCount = (visibleCount + pageSize)
                                                .coerceAtMost(stories.size)
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.height(48.dp))
                        }
                        if (wide) {
                            Column(
                                modifier = Modifier
                                    .width(340.dp)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(start = 8.dp, top = 20.dp, end = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                BrandHeroCard()
                                RankingBoard(stories)
                                TrendingCard(stories)
                                Spacer(Modifier.height(48.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateStoryDialog(
            onDismiss = { showCreate = false },
            onSubmit = { request ->
                scope.launch {
                    try {
                        DonationApi.createStory(request)
                        showCreate = false
                        refresh()
                    } catch (t: Throwable) {
                        actionError = "사연 등록 실패: ${t.message}"
                    }
                }
            },
        )
    }

    certifyTarget?.let { target ->
        CertifyDialog(
            story = target,
            onDismiss = { certifyTarget = null },
            onSubmit = { request ->
                scope.launch {
                    try {
                        DonationApi.certify(target.id, request)
                        certifyTarget = null
                        refresh()
                    } catch (t: Throwable) {
                        actionError = "인증 실패: ${t.message}"
                    }
                }
            },
        )
    }
}

// --- Top bar (sticky) ---
@Composable
private fun TopBar(onCreateClick: () -> Unit) {
    Surface(
        color = White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark(size = 34.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("my-donation", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onCreateClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.height(40.dp),
                    ) {
                        Text("＋ 사연 올리기", color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Gray200))
        }
    }
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(Blue600, Blue500))),
        contentAlignment = Alignment.Center,
    ) {
        Text("♥", color = White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.5).sp)
    }
}

// --- Hero stats (Toss-style big number) ---
@Composable
private fun HeroStatsCard(stories: List<StoryPost>) {
    val totalAmount = stories.sumOf { it.totalDonated }
    val certCount = stories.sumOf { it.certifications.size }
    val storyCount = stories.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Gray50),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Blue50)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("오늘의 선의", color = Blue600, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("실시간", color = Gray500, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("누적 기부액", color = Gray700, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(
                "₩${formatAmount(totalAmount)}",
                color = Gray900,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStat(modifier = Modifier.weight(1f), label = "참여 사연", value = "${storyCount}건")
                MiniStat(modifier = Modifier.weight(1f), label = "인증 완료", value = "${certCount}회")
                MiniStat(modifier = Modifier.weight(1f), label = "평균 모금", value = if (storyCount > 0) "₩${formatAmount(totalAmount / storyCount)}" else "-")
            }
        }
    }
}

@Composable
private fun MiniStat(modifier: Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(White)
            .border(1.dp, Gray200, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(label, color = Gray500, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

// --- Composer prompt (X-style "What's happening?") ---
@Composable
private fun ComposerPrompt(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Blue50),
                contentAlignment = Alignment.Center,
            ) {
                Text("＋", color = Blue600, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("오늘 어떤 사연을 나누실까요?", color = Gray900, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("클릭해서 사연을 등록하세요", color = Gray500, fontSize = 12.sp)
            }
            Surface(
                color = Blue600,
                shape = RoundedCornerShape(20.dp),
            ) {
                Text(
                    "작성",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun ActionErrorChip(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFF0EF))
            .border(1.dp, Color(0xFFFFD4D1), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("⚠", color = Danger, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(message, color = Danger, fontSize = 13.sp)
    }
}

@Composable
private fun FeedSectionHeader(count: Int, loading: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("최근 사연", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
        Spacer(Modifier.width(8.dp))
        Surface(color = Gray100, shape = RoundedCornerShape(8.dp)) {
            Text(
                "$count",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                color = Gray700,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.weight(1f))
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = Blue600,
            )
        }
    }
}

// --- Story feed card ---
@Composable
private fun StoryCard(
    story: StoryPost,
    onCertifyClick: () -> Unit,
    onCopyAccount: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Blue50),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(story.author.take(1), color = Blue600, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(story.author, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Gray900)
                        Spacer(Modifier.width(6.dp))
                        Text("· @${story.author.lowercase()}", color = Gray500, fontSize = 13.sp)
                    }
                    Text("사연 작성자", color = Gray500, fontSize = 12.sp)
                }
                if (story.certifications.isNotEmpty()) {
                    Surface(color = Blue50, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "인증 ${story.certifications.size}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Blue600,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Text(story.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Gray900)
            Text(story.content, fontSize = 14.sp, color = Gray700, lineHeight = 20.sp)

            // Donation summary (Toss-style)
            Surface(
                color = Gray50,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("현재까지 모인 금액", color = Gray500, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "₩${formatAmount(story.totalDonated)}",
                                color = Gray900,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            color = Blue50,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                "₩${formatAmount(story.certifications.sumOf { it.amount })} 최근",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Blue600,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("계좌정보", color = Gray500, fontSize = 11.sp)
                            Text(story.accountInfo, fontSize = 13.sp, color = Gray900, fontWeight = FontWeight.Medium)
                        }
                        OutlinedButton(
                            onClick = onCopyAccount,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Gray300),
                        ) {
                            Text("복사", color = Gray700, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (story.certifications.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("최근 인증", color = Gray500, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    story.certifications.takeLast(3).reversed().forEach { cert ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Blue500),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("${cert.donorName} 님이 인증", fontSize = 12.sp, color = Gray700)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "₩${formatAmount(cert.amount)}",
                                fontSize = 12.sp,
                                color = Blue600,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onCertifyClick,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("송금 인증하기", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

// --- Right rail ---
@Composable
private fun BrandHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Blue600, Blue500)),
                ),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("함께 쓰는", color = White.copy(alpha = 0.85f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("선의의 피드", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "작은 마음이 모여 큰 이야기가 됩니다",
                    color = White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun RankingBoard(stories: List<StoryPost>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TOP 3 랭킹", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
                Spacer(Modifier.weight(1f))
                Text("실시간", color = Gray500, fontSize = 11.sp)
            }
            if (stories.isEmpty()) {
                Text("아직 등록된 사연이 없습니다", color = Gray500, fontSize = 12.sp)
            } else {
                stories.take(3).forEachIndexed { index, story ->
                    RankRow(index + 1, story)
                }
            }
        }
    }
}

@Composable
private fun RankRow(rank: Int, story: StoryPost) {
    val color = when (rank) {
        1 -> Gold
        2 -> Silver
        else -> Bronze
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Text("$rank", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                story.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("@${story.author}", color = Gray500, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "₩${formatAmount(story.totalDonated)}",
                color = Blue600,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
            )
            Text("${story.certifications.size}건 인증", color = Gray500, fontSize = 10.sp)
        }
    }
}

@Composable
private fun TrendingCard(stories: List<StoryPost>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("오늘의 통계", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
            TrendRow("전체 사연 수", "${stories.size}건")
            TrendRow("총 인증 건수", "${stories.sumOf { it.certifications.size }}회")
            TrendRow(
                "최다 모금 사연",
                stories.maxByOrNull { it.totalDonated }?.title?.take(14) ?: "-",
            )
            TrendRow(
                "최다 인증 사연",
                stories.maxByOrNull { it.certifications.size }?.title?.take(14) ?: "-",
            )
        }
    }
}

@Composable
private fun TrendRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Gray500, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = Gray900, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

// --- Dialogs ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateStoryDialog(
    onDismiss: () -> Unit,
    onSubmit: (CreateStoryRequest) -> Unit,
) {
    var author by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("") }
    val valid = author.isNotBlank() && title.isNotBlank() &&
            content.isNotBlank() && account.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = White,
        title = {
            Column {
                Text("사연 올리기", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
                Spacer(Modifier.height(2.dp))
                Text("도움이 필요한 사연을 공유하세요", fontSize = 13.sp, color = Gray500)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TossField(label = "닉네임", value = author, onValueChange = { author = it })
                TossField(label = "사연 제목", value = title, onValueChange = { title = it })
                TossField(
                    label = "사연 내용",
                    value = content,
                    onValueChange = { content = it },
                    minHeight = 120.dp,
                    singleLine = false,
                )
                TossField(label = "계좌번호 또는 송금 링크", value = account, onValueChange = { account = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (valid) {
                        onSubmit(
                            CreateStoryRequest(
                                author = author.trim(),
                                title = title.trim(),
                                content = content.trim(),
                                accountInfo = account.trim(),
                            ),
                        )
                    }
                },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue600,
                    disabledContainerColor = Gray200,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text("등록하기", color = White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = Gray500, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CertifyDialog(
    story: StoryPost,
    onDismiss: () -> Unit,
    onSubmit: (CertifyRequest) -> Unit,
) {
    var donorName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var imageBase64 by remember { mutableStateOf<String?>(null) }
    val valid = donorName.isNotBlank() &&
            amountText.toLongOrNull()?.let { it > 0 } == true &&
            imageBase64 != null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = White,
        title = {
            Column {
                Text("송금 인증", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray900)
                Spacer(Modifier.height(2.dp))
                Text(story.title, fontSize = 13.sp, color = Gray500, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TossField(label = "기부자 닉네임", value = donorName, onValueChange = { donorName = it })
                TossField(
                    label = "송금 금액 (원)",
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    keyboardType = KeyboardType.Number,
                )
                Column {
                    Text("이체확인증", color = Gray700, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { pickImageAsBase64 { imageBase64 = it } },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (imageBase64 == null) Gray300 else Blue600),
                    ) {
                        Text(
                            if (imageBase64 == null) "이미지 파일 선택" else "이미지 선택됨 ✓",
                            color = if (imageBase64 == null) Gray700 else Blue600,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: return@Button
                    val image = imageBase64 ?: return@Button
                    onSubmit(
                        CertifyRequest(
                            donorName = donorName.trim(),
                            amount = amount,
                            imageBase64 = image,
                            timestamp = nowTimestamp(),
                        ),
                    )
                },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue600,
                    disabledContainerColor = Gray200,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text("인증 제출", color = White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = Gray500, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TossField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minHeight: androidx.compose.ui.unit.Dp = 48.dp,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column {
        Text(label, color = Gray700, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = minHeight),
            singleLine = singleLine,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Gray50,
                unfocusedContainerColor = Gray50,
                focusedIndicatorColor = Blue600,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun LoadMoreButton(remaining: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Gray200),
    ) {
        Text(
            "더 보기 (+$remaining)",
            color = Gray700,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun ServerUnreachableCard(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Gray200),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("서버에 연결할 수 없습니다", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gray900)
            Text(
                "http://localhost:8080 백엔드가 기동 중인지 확인해 주세요. ($message)",
                fontSize = 13.sp,
                color = Gray500,
            )
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("다시 시도", color = White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun formatAmount(value: Long): String {
    val str = value.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in str.indices.reversed()) {
        sb.append(str[i])
        count++
        if (count % 3 == 0 && i != 0) sb.append(',')
    }
    return sb.reverse().toString()
}
