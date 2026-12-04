package com.poe.app.ui.shopping

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poe.app.AppContainer
import com.poe.app.PoeApp
import com.poe.app.data.model.PlanResult
import com.poe.app.data.model.ShoppingItem
import com.poe.app.data.model.productCategoryLabel
import com.poe.app.ui.IconTile
import com.poe.app.ui.formatGrams
import com.poe.app.ui.formatRub
import com.poe.app.ui.productEmoji
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class ShoppingState(
    val loading: Boolean = true,
    val plan: PlanResult? = null,
    val checked: Set<String> = emptySet()
)

class ShoppingViewModel(private val container: AppContainer) : ViewModel() {

    val state: StateFlow<ShoppingState> = combine(
        container.plans.observePlan(),
        container.prefs.settings
    ) { plan, settings ->
        ShoppingState(loading = false, plan = plan, checked = settings.checkedItems)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShoppingState())

    fun toggle(productId: String) {
        viewModelScope.launch { container.prefs.toggleChecked(productId) }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { ShoppingViewModel(container) }
        }
    }
}

@Composable
fun ShoppingListScreen() {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val vm: ShoppingViewModel = viewModel(factory = ShoppingViewModel.factory(container))
    val state by vm.state.collectAsState()

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val plan = state.plan
    if (plan == null || plan.shopping.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Сначала создайте план")
        }
        return
    }

    val checkedSum = plan.shopping.filter { it.productId in state.checked }.sumOf { it.totalPrice }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val text = buildShareText(plan, state.checked)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                        putExtra(Intent.EXTRA_SUBJECT, "Список покупок — Plan of Existence")
                    }
                    context.startActivity(Intent.createChooser(intent, "Поделиться списком"))
                }
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Text("  Поделиться")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Итого", style = MaterialTheme.typography.titleMedium)
                            Text(
                                formatRub(plan.totalCost),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.padding(3.dp))
                        val checkedCount = plan.shopping.count { it.productId in state.checked }
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = {
                                if (plan.shopping.isEmpty()) 0f
                                else checkedCount.toFloat() / plan.shopping.size
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.padding(3.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Собрано: $checkedCount из ${plan.shopping.size} · ${formatRub(checkedSum)}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "${plan.storeName} · ${plan.persons} чел. · ${plan.periodDays} дн.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            val grouped = plan.shopping.groupBy { it.category }
            grouped.forEach { (category, items) ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        IconTile(productEmoji(category), size = 34.dp)
                        Spacer(Modifier.padding(5.dp))
                        Text(
                            productCategoryLabel(category),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                items(items.size, key = { items[it].productId }) { i ->
                    ShoppingRow(items[i], items[i].productId in state.checked) {
                        vm.toggle(items[i].productId)
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.padding(bottom = 72.dp)) }
        }
    }
}

@Composable
private fun ShoppingRow(item: ShoppingItem, checked: Boolean, onToggle: () -> Unit) {
    val textColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(250),
        label = "checkedColor"
    )
    val alpha by animateFloatAsState(
        targetValue = if (checked) 0.6f else 1f,
        animationSpec = tween(250),
        label = "checkedAlpha"
    )
    Card(modifier = Modifier.fillMaxWidth().alpha(alpha)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    textDecoration = if (checked) TextDecoration.LineThrough else null,
                    color = textColor
                )
                Text(
                    "${item.packs} уп. × ${formatGrams(item.packSize)} " +
                            "(нужно ${formatGrams(item.gramsNeeded)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRub(item.totalPrice))
                Text(
                    "${formatRub(item.packPrice)}/уп.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun buildShareText(plan: PlanResult, checked: Set<String>): String {
    val sb = StringBuilder()
    sb.appendLine("Список покупок — ${plan.storeName}")
    sb.appendLine("${plan.persons} чел., ${plan.periodDays} дн., бюджет ${plan.budget.roundToInt()} ₽")
    sb.appendLine()
    plan.shopping.groupBy { it.category }.forEach { (cat, items) ->
        sb.appendLine(productCategoryLabel(cat).uppercase())
        items.forEach { item ->
            val mark = if (item.productId in checked) "[x]" else "[ ]"
            sb.appendLine(
                "$mark ${item.name} — ${item.packs} уп. (${formatGrams(item.gramsNeeded)}) — " +
                        "${item.totalPrice.roundToInt()} ₽"
            )
        }
        sb.appendLine()
    }
    sb.appendLine("ИТОГО: ${plan.totalCost.roundToInt()} ₽")
    return sb.toString()
}
