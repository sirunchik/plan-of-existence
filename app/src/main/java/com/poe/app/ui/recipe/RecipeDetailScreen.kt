package com.poe.app.ui.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.poe.app.PoeApp
import com.poe.app.data.model.RecipeEntity
import com.poe.app.data.model.categoryLabel
import com.poe.app.data.model.equipmentLabel
import com.poe.app.data.model.requiredEquipment
import com.poe.app.ui.formatGrams
import com.poe.app.ui.formatRub
import com.poe.app.ui.isLandscape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(recipeId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val recipe by produceState<RecipeEntity?>(initialValue = null, recipeId) {
        value = container.db.recipeDao().getById(recipeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "Рецепт") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        val r = recipe
        if (r == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(r.cuisine) })
                AssistChip(onClick = {}, label = { Text(categoryLabel(r.category)) })
                AssistChip(onClick = {}, label = { Text("${r.timeMin} мин") })
            }

            val equipment = requiredEquipment(r)
            if (equipment.isNotEmpty()) {
                Text("Понадобится", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    equipment.forEach { eq ->
                        AssistChip(onClick = {}, label = { Text(equipmentLabel(eq)) })
                    }
                }
            }

            val ingredientsBlock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("КБЖУ на порцию", style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        NutriCell("Ккал", "${r.kcal.toInt()}")
                        NutriCell("Белки", "${"%.1f".format(r.protein)} г")
                        NutriCell("Жиры", "${"%.1f".format(r.fat)} г")
                        NutriCell("Углеводы", "${"%.1f".format(r.carbs)} г")
                    }
                    Text(
                        "Себестоимость порции: ${formatRub(r.costRub)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    Text("Ингредиенты", style = MaterialTheme.typography.titleSmall)
                    r.ingredients.forEach { ing ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ing.name, modifier = Modifier.weight(1f))
                            Text(
                                formatGrams(ing.g),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            val stepsBlock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Приготовление", style = MaterialTheme.typography.titleSmall)
                    Text(r.steps, style = MaterialTheme.typography.bodyLarge)
                    OutlinedButton(
                        onClick = {
                            val query = android.net.Uri.encode("рецепт ${r.name} пошагово")
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://www.google.com/search?q=$query")
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Подробный рецепт в интернете")
                    }
                }
            }

            if (isLandscape()) {
                // В альбомной ориентации — две колонки: ингредиенты слева, шаги справа
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Box(Modifier.weight(1f)) { ingredientsBlock() }
                    Box(Modifier.weight(1f)) { stepsBlock() }
                }
            } else {
                ingredientsBlock()
                HorizontalDivider()
                stepsBlock()
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NutriCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
