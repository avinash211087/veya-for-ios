package com.veya.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaType

/**
 * Round merchant tile:
 * 1. Bundled logo at `res/drawable/brand_<id>` if present
 * 2. Else known-brand colour + initial
 * 3. Else first letter on 15% category tint
 */
@Composable
fun MerchantMonogram(
    merchant: String,
    categoryName: String? = null,
    brandId: String? = null,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resolvedBrandId = brandId ?: KnownBrands.idFor(merchant)
    val logoRes = resolvedBrandId?.let { id ->
        context.resources.getIdentifier("brand_$id", "drawable", context.packageName)
            .takeIf { it != 0 }
    }

    val initial = merchant.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val brandColor = resolvedBrandId?.let { KnownBrands.colorFor(it) }
    val categoryTint = CategoryTint.forName(categoryName ?: "Uncategorised")

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                when {
                    logoRes != null -> Color.Transparent
                    brandColor != null -> brandColor
                    else -> categoryTint.copy(alpha = 0.15f)
                },
            ),
    ) {
        if (logoRes != null) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = merchant,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        } else {
            Text(
                text = initial,
                style = VeyaType.section.copy(
                    color = if (brandColor != null) VeyaColors.bg else categoryTint,
                ),
            )
        }
    }
}

object KnownBrands {
    private val brands = mapOf(
        "swiggy" to Color(0xFFFC8019),
        "zomato" to Color(0xFFE23744),
        "blinkit" to Color(0xFF0C831F),
        "zepto" to Color(0xFF3B0A6D),
        "bigbasket" to Color(0xFF84C225),
        "uber" to Color(0xFF000000),
        "ola" to Color(0xFF000000),
        "rapido" to Color(0xFFFFC200),
        "amazon" to Color(0xFF232F3E),
        "flipkart" to Color(0xFF2874F0),
        "myntra" to Color(0xFFFF3F6C),
        "netflix" to Color(0xFFE50914),
        "spotify" to Color(0xFF1DB954),
        "hotstar" to Color(0xFF0A1C3F),
        "zerodha" to Color(0xFF387ED1),
        "groww" to Color(0xFF00B386),
    )

    fun idFor(merchant: String): String? {
        val key = merchant.lowercase().trim()
        return brands.keys.firstOrNull { key.contains(it) }
    }

    fun colorFor(id: String): Color? = brands[id]
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun MerchantMonogramPreview() {
    VeyaPreview {
        MerchantMonogram(merchant = "Swiggy", categoryName = "Food & Dining")
    }
}
