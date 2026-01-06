package com.ghafour.marrakechguide.ui.screen.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.ghafour.marrakechguide.data.model.Category
import com.ghafour.marrakechguide.data.model.Experience
import com.ghafour.marrakechguide.data.model.Place
import com.ghafour.marrakechguide.ui.components.PlaceCard
import com.ghafour.marrakechguide.ui.components.CategoryChip
import com.ghafour.marrakechguide.ui.components.ExperienceCard
import com.ghafour.marrakechguide.ui.components.CultureSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: com.ghafour.marrakechguide.ui.viewmodel.HomeViewModel,
    navController: NavController,
    onSearchClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Search Bar
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSearchClick),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Search places...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Categories
                item {
                    Column {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.categories) { category ->
                                CategoryChip(
                                    category = category,
                                    onClick = {
                                        selectedCategoryId = if (selectedCategoryId == category.id) null else category.id
                                    },
                                    isSelected = selectedCategoryId == category.id
                                )
                            }
                        }
                    }
                }

                // Show filtered content if category is selected
                if (selectedCategoryId != null) {
                    val categoryPlaces = uiState.placesByCategory[selectedCategoryId] ?: emptyList()
                    val selectedCategory = uiState.categories.find { it.id == selectedCategoryId }
                    
                    item {
                        CategoryContentSection(
                            category = selectedCategory,
                            places = categoryPlaces,
                            navController = navController,
                            onClearFilter = { selectedCategoryId = null }
                        )
                    }
                } else {
                    // Trending Places
                    item {
                        SectionHeader(
                            title = "Trending Places",
                            items = uiState.trendingPlaces
                        ) {
                            if (uiState.trendingPlaces.isEmpty()) {
                                EmptyState(
                                    message = "No trending places available",
                                    modifier = Modifier.height(200.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(uiState.trendingPlaces) { place ->
                                        PlaceCard(
                                            place = place,
                                            onClick = {
                                                navController.navigate(
                                                    com.ghafour.marrakechguide.ui.navigation.Screen.PlaceDetail.createRoute(place.id)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Experiences Section
                    item {
                        SectionHeader(
                            title = "Experiences",
                            items = uiState.experiences
                        ) {
                            if (uiState.experiences.isEmpty()) {
                                EmptyState(
                                    message = "No experiences available at the moment",
                                    modifier = Modifier.height(200.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(uiState.experiences) { experience ->
                                        ExperienceCard(
                                            experience = experience,
                                            onClick = {
                                                navController.navigate(
                                                    com.ghafour.marrakechguide.ui.navigation.Screen.ExperienceDetail.createRoute(experience.id)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Culture Section
                    item {
                        CultureSection()
                    }

                    // Category Sections
                    uiState.categories.forEach { category ->
                        val categoryPlaces = uiState.placesByCategory[category.id] ?: emptyList()
                        val categoryVideos = uiState.videosByCategory[category.id] ?: emptyList()
                        
                        // For Shopping category, always prioritize videos and never show places
                        val isShoppingCategory = category.id == "cat_shopping"
                        val shouldShowVideos = isShoppingCategory && categoryVideos.isNotEmpty()
                        val shouldShowPlaces = !isShoppingCategory && categoryPlaces.isNotEmpty()
                        val hasContent = shouldShowVideos || shouldShowPlaces
                        
                        item {
                            SectionHeader(
                                title = category.name,
                                items = if (shouldShowVideos) categoryVideos else categoryPlaces,
                                showSeeAll = hasContent,
                                onSeeAll = {
                                    selectedCategoryId = category.id
                                }
                            ) {
                                when {
                                    shouldShowVideos -> {
                                        // Show videos (mandatory for Shopping category)
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            items(categoryVideos) { video ->
                                                com.ghafour.marrakechguide.ui.components.VideoCard(
                                                    video = video,
                                                    onClick = {
                                                        // Open YouTube video URL
                                                        video.videoUrl?.let { url ->
                                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                            intent.setPackage("com.google.android.youtube")
                                                            try {
                                                                context.startActivity(intent)
                                                            } catch (e: Exception) {
                                                                // If YouTube app is not installed, open in browser
                                                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                                context.startActivity(browserIntent)
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    shouldShowPlaces -> {
                                        // Show places (for other categories)
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            items(categoryPlaces) { place ->
                                                PlaceCard(
                                                    place = place,
                                                    onClick = {
                                                        navController.navigate(
                                                            com.ghafour.marrakechguide.ui.navigation.Screen.PlaceDetail.createRoute(place.id)
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        // Empty state (only show if not Shopping category)
                                        if (!isShoppingCategory) {
                                            EmptyState(
                                                message = "No content in ${category.name} category yet",
                                                modifier = Modifier.height(150.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Recommended for You
                    if (uiState.recommendedPlaces.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Recommended for You",
                                items = uiState.recommendedPlaces
                            ) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.height(400.dp)
                                ) {
                                    items(uiState.recommendedPlaces) { place ->
                                        PlaceCard(
                                            place = place,
                                            onClick = {
                                                navController.navigate(
                                                    com.ghafour.marrakechguide.ui.navigation.Screen.PlaceDetail.createRoute(place.id)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    items: List<*>,
    showSeeAll: Boolean = false,
    onSeeAll: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (showSeeAll && items.isNotEmpty()) {
                TextButton(onClick = onSeeAll) {
                    Text("See All")
                }
            }
        }
        content()
    }
}

@Composable
fun CategoryContentSection(
    category: Category?,
    places: List<Place>,
    navController: NavController,
    onClearFilter: () -> Unit
) {
    Column {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onClearFilter) {
                Text("← Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = category?.name ?: "Category",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (places.isEmpty()) {
            EmptyState(
                message = "No places found in this category",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(places) { place ->
                    PlaceCard(
                        place = place,
                        onClick = {
                            navController.navigate(
                                com.ghafour.marrakechguide.ui.navigation.Screen.PlaceDetail.createRoute(place.id)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
