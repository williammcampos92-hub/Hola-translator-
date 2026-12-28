package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AvatarEmotion
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.VoidBlack

@Composable
fun HoloChamberBackground(
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(600),
        label = "chamber_accent"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_holo_stage_bg)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AsyncImage(
            model = R.drawable.img_holo_stage_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.42f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to VoidBlack.copy(alpha = 0.78f),
                        0.38f to animatedAccent.copy(alpha = 0.08f),
                        0.75f to VoidBlack.copy(alpha = 0.76f),
                        1.0f to VoidBlack.copy(alpha = 0.94f)
                    )
                )
        )
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorderSubtle,
    containerColor: Color = GlassSurface,
    cornerRadius: Int = 20,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(content = content)
    }
}

@Composable
fun EmotionPill(
    emotion: AvatarEmotion,
    statusLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val glow by animateColorAsState(
        targetValue = emotion.primaryGlow,
        animationSpec = tween(420),
        label = "pill_glow"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = glow.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, glow.copy(alpha = 0.48f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(glow)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = (statusLabel ?: emotion.displayLabel).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = glow
            )
        }
    }
}
