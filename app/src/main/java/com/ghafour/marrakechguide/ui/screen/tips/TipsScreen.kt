package com.ghafour.marrakechguide.ui.screen.tips

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen() {
    val tips = listOf(
        "Safety" to "Marrakech is generally safe, but be cautious of pickpockets in crowded areas. Keep valuables secure and be aware of your surroundings.",
        "Transport" to "Taxis are the main form of transport. Always agree on a price before getting in. The medina is best explored on foot.",
        "Culture" to "Dress modestly, especially when visiting mosques. Learn a few basic Arabic or French phrases to show respect.",
        "Scams to Avoid" to "Be wary of 'guides' who approach you. Only use official guides. Don't follow strangers to 'special shops'.",
        "Useful Phrases" to "Hello: Salam / Bonjour\nThank you: Shukran / Merci\nHow much?: Bshhal? / Combien?\nYes: Iyeh / Oui\nNo: La / Non"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Practical Tips") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tips) { (title, content) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = content,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

