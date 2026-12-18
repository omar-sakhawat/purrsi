package com.purrsi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.data.PurrsiAccessory
import com.purrsi.ui.skin.dexShape
import com.purrsi.ui.skin.dexStroke

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PurrsiWardrobeSheet(
    activeAccessory: PurrsiAccessory,
    isFa: Boolean,
    onSelectAccessory: (PurrsiAccessory) -> Unit,
    onClose: () -> Unit
) {
    val win = LocalDexWindow.current
    DexSheet(
        visible = true,
        onDismiss = onClose,
        isFa = isFa,
        title = if (isFa) "کمد لباس و اکسسوری" else "Wardrobe & Shop",
        subtitle = if (isFa) "استایل خاص خودتان را روی پرسی امتحان کنید" else "Customize Purrsi with 3D accessories",
        maxWidth = win.sheetMaxWidth,
        heightFraction = 0.82f,
        content = {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 2,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PurrsiAccessory.entries.forEach { item ->
                        val active = activeAccessory == item
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(dexShape(14.dp))
                                .background(if (active) DexPurple.copy(alpha = 0.28f) else DexSurface)
                                .border(
                                    width = 1.dp,
                                    color = if (active) DexPurpleGlow else DexBorder,
                                    shape = dexShape(14.dp)
                                )
                                .clickable { onSelectAccessory(item) }
                                .padding(horizontal = 12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(DexPurple.copy(alpha = 0.20f))
                                    .border(dexStroke(), DexPurpleBright.copy(alpha = 0.5f), CircleShape)
                            ) {
                                DexIconCrown(size = 18.dp, tint = if (active) Color(0xFFFBBF24) else DexTextMuted)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.localized(isFa),
                                    color = if (active) dexInk() else DexTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isFa) "آماده استفاده" else "Ready to wear",
                                    color = DexTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            if (active) {
                                DexIconCheck(size = 15.dp, tint = DexTealDot)
                            }
                        }
                    }
                }
            }
        }
    )
}
