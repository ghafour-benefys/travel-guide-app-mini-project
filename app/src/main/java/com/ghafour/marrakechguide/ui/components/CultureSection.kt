package com.ghafour.marrakechguide.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class CultureInfo(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun CultureSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Marrakech Culture",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val cultureInfo = getCultureInfo()
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(cultureInfo) { info ->
                CultureCard(cultureInfo = info)
            }
        }
    }
}

@Composable
fun CultureCard(cultureInfo: CultureInfo) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(200.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            cultureInfo.color.copy(alpha = 0.1f),
                            cultureInfo.color.copy(alpha = 0.05f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Icon
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cultureInfo.color.copy(alpha = 0.2f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = cultureInfo.icon,
                            contentDescription = cultureInfo.title,
                            tint = cultureInfo.color,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title
                Text(
                    text = cultureInfo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = cultureInfo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4
                )
            }
        }
    }
}

@Composable
private fun getCultureInfo(): List<CultureInfo> {
    val colorScheme = MaterialTheme.colorScheme
    return listOf(
        CultureInfo(
            title = "Islamic Architecture",
            description = "Marrakech showcases stunning Islamic architecture with intricate geometric patterns, zellige tilework, and beautiful archways. The Koutoubia Mosque and Bahia Palace are prime examples of this rich architectural heritage.",
            icon = Icons.Default.Home,
            color = colorScheme.primary
        ),
        CultureInfo(
            title = "Traditional Crafts",
            description = "The city is renowned for its artisan crafts including leather goods, pottery, metalwork, and textiles. Visit the souks to watch skilled craftsmen create beautiful handmade items using techniques passed down for generations.",
            icon = Icons.Default.Star,
            color = colorScheme.secondary
        ),
        CultureInfo(
            title = "Culinary Heritage",
            description = "Moroccan cuisine is a fusion of Berber, Arab, and Mediterranean influences. Experience tagines, couscous, pastilla, and mint tea. The food culture emphasizes sharing meals and hospitality, central to Moroccan life.",
            icon = Icons.Default.Info,
            color = Color(0xFF8B4513) // Brown color for food
        ),
        CultureInfo(
            title = "Music & Festivals",
            description = "Marrakech comes alive with traditional music, especially during festivals. Experience Gnaoua music, Berber folk songs, and the vibrant atmosphere of Jemaa el-Fnaa square where performers gather nightly.",
            icon = Icons.Default.Favorite,
            color = colorScheme.error
        ),
        CultureInfo(
            title = "Hammam Tradition",
            description = "The hammam is a cornerstone of Moroccan culture, serving as both a cleansing ritual and social gathering place. This traditional steam bath experience has been practiced for centuries and remains an important part of daily life.",
            icon = Icons.Default.Info,
            color = colorScheme.primaryContainer
        ),
        CultureInfo(
            title = "Language & Etiquette",
            description = "Arabic and Berber are the main languages, with French widely spoken. Key phrases: 'Salam' (hello), 'Shukran' (thank you). Respect local customs: dress modestly, remove shoes in homes, and always accept mint tea when offered.",
            icon = Icons.Default.Person,
            color = colorScheme.secondaryContainer
        )
    )
}

