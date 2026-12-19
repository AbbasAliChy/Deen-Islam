package com.deenislam.app.ui.screens

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.toBengaliDigits
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.AmiriFamily
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent

private data class Dhikr(val name: String, val arabic: String)

private val DHIKRS = listOf(
    Dhikr("সুবহানাল্লাহ", "سُبْحَانَ اللَّهِ"),
    Dhikr("আলহামদুলিল্লাহ", "الْحَمْدُ لِلَّهِ"),
    Dhikr("আল্লাহু আকবার", "اللَّهُ أَكْبَرُ"),
    Dhikr("লা ইলাহা ইল্লাল্লাহ", "لَا إِلٰهَ إِلَّا اللَّهُ"),
    Dhikr("আস্তাগফিরুল্লাহ", "أَسْتَغْفِرُ اللَّهَ"),
)

private val TARGETS = listOf(33, 99, 100)

@Composable
fun TasbihScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    var state by remember {
        mutableStateOf(
            AppPreferences.tasbih(context).let {
                it.copy(
                    dhikrIndex = it.dhikrIndex.coerceIn(0, DHIKRS.lastIndex),
                    target = if (it.target in TARGETS) it.target else 33,
                )
            },
        )
    }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        AppPreferences.saveTasbih(context, state)
    }

    val dhikr = DHIKRS[state.dhikrIndex]
    val target = state.target

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHero(
            title = "তাসবিহ",
            subtitle = "জিকর কাউন্টার — প্রতিবার ${toBengaliDigits(target.toString())} বার",
            arabic = "سُبْحَانَ اللَّهِ",
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DHIKRS.forEachIndexed { index, item ->
                FilterChip(
                    selected = state.dhikrIndex == index,
                    onClick = {
                        state = state.copy(dhikrIndex = index, count = 0)
                    },
                    label = { Text(item.name) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = state.dhikrIndex == index,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "লক্ষ্য",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TARGETS.forEach { value ->
                FilterChip(
                    selected = target == value,
                    onClick = { state = state.copy(target = value, count = 0) },
                    label = { Text(toBengaliDigits(value.toString())) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = target == value,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = GoldAccent,
                    ),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                dhikr.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                dhikr.arabic,
                fontFamily = AmiriFamily,
                fontSize = 28.sp,
                lineHeight = 44.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(Modifier.height(14.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(232.dp)) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = GoldAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * state.count / target,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldRich, EmeraldPrimary, EmeraldDeep)))
                        .semantics {
                            contentDescription = "তাসবিহ গণনা। ${dhikr.name}। বর্তমান ${toBengaliDigits(state.count.toString())} বার"
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClickLabel = "গণনা বাড়ান",
                            role = Role.Button,
                        ) {
                            val nextCount = state.count + 1
                            if (nextCount >= target) {
                                view.performHapticFeedback(
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        HapticFeedbackConstants.CONFIRM
                                    } else {
                                        HapticFeedbackConstants.LONG_PRESS
                                    },
                                )
                                state = state.copy(count = 0, total = state.total + 1)
                            } else {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                state = state.copy(count = nextCount, total = state.total + 1)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            toBengaliDigits(state.count.toString()),
                            color = Color.White,
                            fontSize = 60.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "/ ${toBengaliDigits(target.toString())} • ট্যাপ করুন",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "মোট জিকর: ${toBengaliDigits(state.total.toString())}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = CircleShape,
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Text("রিসেট")
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("গণনা রিসেট করবেন?") },
            text = { Text("বর্তমান গণনা ও মোট জিকর মুছে যাবে।") },
            confirmButton = {
                TextButton(onClick = {
                    state = state.copy(count = 0, total = 0)
                    showResetDialog = false
                }) { Text("রিসেট") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("বাতিল") }
            },
        )
    }
}
