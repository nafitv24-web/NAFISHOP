package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

/**
 * NAFI KHATA Logo Badge displaying the custom squircle logo artwork
 */
@Composable
fun NafiShopLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF9EE)),
        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(TongGoldLight, TongGold, TongGoldLight))),
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.nafi_khata_logo),
            contentDescription = "NAFI KHATA Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
        )
    }
}

/**
 * Full Brand Header Card with NAFI KHATA Logo and Typography
 */
@Composable
fun NafiShopFullBrandCard(
    modifier: Modifier = Modifier,
    tagline: String = "দোকানদারের হিসাবের বিশ্বস্ত সঙ্গী",
    showTagline: Boolean = true
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NafiShopLogoBadge(size = 112.dp)

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "NAFI KHATA",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 1.2.sp
            )

            if (showTagline) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Small inline logo for TopAppBar & Row headers
 */
@Composable
fun NafiShopSmallLogo(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Surface(
        shape = shape,
        color = Color(0xFFFDF9EE),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFD97706)),
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.nafi_khata_logo),
            contentDescription = "NAFI KHATA Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
        )
    }
}
