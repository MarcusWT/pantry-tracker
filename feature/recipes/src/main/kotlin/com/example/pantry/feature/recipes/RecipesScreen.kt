package com.example.pantry.feature.recipes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pantry.core.designsystem.component.EmptyScreen
import com.example.pantry.core.designsystem.component.ErrorScreen
import com.example.pantry.core.designsystem.component.ExpiryStatus
import com.example.pantry.core.designsystem.component.ExpiryStatusChip
import com.example.pantry.core.designsystem.component.LoadingScreen
import com.example.pantry.core.domain.entity.RecipeSuggestion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipesScreen(
    uiState: RecipesUiState,
    onRefresh: () -> Unit,
) {
    val isRefreshing = uiState is RecipesUiState.Loading

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when (uiState) {
            is RecipesUiState.Loading -> LoadingScreen()

            is RecipesUiState.Error -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ErrorScreen(message = uiState.message)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRefresh) {
                    Text("Retry")
                }
            }

            is RecipesUiState.Empty -> EmptyScreen(
                message = "No recipe suggestions yet. Add items to your pantry to get started!",
            )

            is RecipesUiState.Success -> RecipesSuccessContent(uiState = uiState)
        }
    }
}

@Composable
private fun RecipesSuccessContent(uiState: RecipesUiState.Success) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (uiState.isOfflineFallback) {
            item {
                OfflineBanner()
            }
        }
        items(
            items = uiState.recipes,
            key = { it.id },
        ) { recipe ->
            RecipeCard(recipe = recipe)
        }
    }
}

@Composable
private fun OfflineBanner() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Text(
            text = "Showing offline recipes — connect to internet for more suggestions",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun RecipeCard(recipe: RecipeSuggestion) {
    var expanded by remember { mutableStateOf(false) }

    val totalCount = recipe.matchedIngredients.size + recipe.missingIngredients.size
    val matchLabel = "${recipe.matchedIngredients.size}/$totalCount ingredients"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Collapsed content: thumbnail + title + match chip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (recipe.thumbnailUrl != null) {
                    AsyncImage(
                        model = recipe.thumbnailUrl,
                        contentDescription = recipe.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(MaterialTheme.shapes.small),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ExpiryStatusChip(
                        status = ExpiryStatus.OK,
                        label = matchLabel,
                    )
                }
            }

            // Expanded content
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    if (recipe.matchedIngredients.isNotEmpty()) {
                        Text(
                            text = "In your pantry",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            recipe.matchedIngredients.forEach { ingredient ->
                                ExpiryStatusChip(
                                    status = ExpiryStatus.OK,
                                    label = ingredient,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (recipe.missingIngredients.isNotEmpty()) {
                        Text(
                            text = "Still needed",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            recipe.missingIngredients.forEach { ingredient ->
                                // Use a neutral chip: grey via EXPIRING_SOON maps to amber — use
                                // a plain SuggestionChip style; we repurpose EXPIRING_SOON
                                // as a "missing/neutral" tone here since the design only defines
                                // three statuses and grey isn't available separately.
                                ExpiryStatusChip(
                                    status = ExpiryStatus.EXPIRING_SOON,
                                    label = ingredient,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    val instructions = recipe.instructions
                    if (!instructions.isNullOrBlank()) {
                        Text(
                            text = "Instructions",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = instructions,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (recipe.sourceUrl != null) {
                        Text(
                            text = "View source",
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
