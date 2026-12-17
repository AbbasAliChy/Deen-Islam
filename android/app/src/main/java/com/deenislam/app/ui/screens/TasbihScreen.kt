package com.deenislam.app.ui.screens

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent

private val DHIKRS = listOf("সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "আল্লাহু আকবার", "লা ইলাহা ইল্লাল্লাহ", "আস্তাগফিরুল্লাহ")

@Composable
fun TasbihScreen() {
    var dhikrIndex by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    val target = 33

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHero(
            title = "তাসবিহ",
            subtitle = "জিকর কাউন্টার — প্রতিবার ৩৩ বার",
            arabic = "سُبْحَانَ اللَّهِ",
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DHIKRS.forEachIndexed { index, dhikr ->
                FilterChip(
                    selected = dhikrIndex == index,
                    onClick = {
                        dhikrIndex = index
                        count = 0
                    },
                    label = { Text(dhikr) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = EmeraldDeep,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = dhikrIndex == index,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = EmeraldPrimary,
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
                DHIKRS[dhikrIndex],
                style = MaterialTheme.typography.headlineSmall,
                color = EmeraldDeep,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(18.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(248.dp)) {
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
                        sweepAngle = 360f * count / target,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldRich, EmeraldPrimary, EmeraldDeep)))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            count++
                            total++
                            if (count >= target) {
                                count = 0
                                dhikrIndex = (dhikrIndex + 1) % DHIKRS.size
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$count",
                            color = Color.White,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "/ $target • ট্যাপ করুন",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "মোট জিকর: $total",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = {
                    count = 0
                    total = 0
                },
                shape = CircleShape,
                modifier = Modifier.padding(top = 10.dp),
            ) {
                Text("রিসেট")
            }
        }
    }
}
