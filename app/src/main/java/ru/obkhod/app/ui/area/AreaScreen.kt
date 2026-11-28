package ru.obkhod.app.ui.area

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.obkhod.app.data.db.ApartmentEntity
import ru.obkhod.app.data.db.EntranceEntity
import ru.obkhod.app.data.db.FloorEntity

/** Данные для экрана участка: подъезды с их краткой статистикой. */
data class EntranceCard(
    val entrance: EntranceEntity,
    val floors: List<FloorEntity>,
    val apartments: List<ApartmentEntity>,
    val visitedCount: Int,
)

/**
 * Экран участка: полное название участка с самого верха (без обрезки),
 * под ним кнопки «Удалённые» и «+ Подъезд», ниже — карточки подъездов.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaScreen(
    areaName: String,
    cards: List<EntranceCard>,
    isPrivate: Boolean = false,
    onAddHouse: ((String, (String?) -> Unit) -> Unit)? = null,
    onDeleteHouse: ((Long) -> Unit)? = null,
    onOpenEntrance: (Long) -> Unit,
    onBack: () -> Unit,
    onAddEntrance: () -> Unit,
    onEditEntrance: (Long) -> Unit,
    onDeleteEntrance: (Long) -> Unit,
    onOpenDeleted: () -> Unit,
) {
    var menuFor by remember { mutableStateOf<EntranceCard?>(null) }
    var deleteFor by remember { mutableStateOf<EntranceCard?>(null) }
    var addHouseDialog by remember { mutableStateOf(false) }
    var houseToDelete by remember { mutableStateOf<ru.obkhod.app.data.db.ApartmentEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
                },
                // Название участка на одном уровне со стрелкой «Назад», без обрезки
                title = {
                    Text(
                        areaName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 3,
                    )
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Кнопки действий
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = onOpenDeleted, modifier = Modifier.weight(1f)) {
                    Text("Удалённые")
                }
                // Частный сектор: добавляются дома, не подъезды
                Button(
                    onClick = if (isPrivate) ({ addHouseDialog = true }) else onAddEntrance,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPrivate) "Дом" else "Подъезд")
                }
            }

            Spacer(Modifier.height(8.dp))

            if (cards.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (isPrivate) "Домов нет.\nДобавьте первый дом кнопкой «+ Дом»."
                        else "Подъездов нет.\nДобавьте первый подъезд кнопкой «+ Подъезд».",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (isPrivate) {
                // Частный сектор: список домов (квартиры служебного подъезда)
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val houses = cards.flatMap { it.apartments }
                        .sortedWith(compareBy({ it.apartmentNumber }, { it.label }))
                    items(houses, key = { it.id }) { house ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Дом № ${house.label ?: house.apartmentNumber}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Обработано: " + if (house.lastVisitAt != null) "да" else "нет",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(onClick = { houseToDelete = house }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить дом")
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(cards, key = { it.entrance.id }) { card ->
                        ElevatedCard(
                            onClick = { onOpenEntrance(card.entrance.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Подъезд № ${card.entrance.entranceNumber}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${card.floors.size} ${ru.obkhod.app.ui.areas.plural("этаж", card.floors.size, "этажа", "этажей")} · " +
                                            "${card.apartments.size} ${ru.obkhod.app.ui.areas.plural("квартира", card.apartments.size, "квартиры", "квартир")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LinearProgressIndicator(
                                            progress = {
                                                if (card.apartments.isEmpty()) 0f
                                                else card.visitedCount.toFloat() / card.apartments.size
                                            },
                                            modifier = Modifier.weight(1f).height(6.dp),
                                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        )
                                        Text(
                                            "${card.visitedCount}/${card.apartments.size}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                IconButton(onClick = { menuFor = card }) { Icon(Icons.Default.MoreVert, "Меню") }
                            }
                        }
                    }
                }
            }
        }
    }

    // Диалог добавления дома (частный сектор)
    if (addHouseDialog) {
        var houseNumber by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addHouseDialog = false },
            title = { Text("Добавить дом") },
            text = {
                OutlinedTextField(
                    value = houseNumber,
                    onValueChange = { houseNumber = it },
                    label = { Text("Номер дома") },
                    supportingText = { Text("Можно с буквой, например 25А") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddHouse?.invoke(houseNumber) { err ->
                            if (err == null) addHouseDialog = false
                        }
                    },
                    enabled = houseNumber.isNotBlank(),
                ) { Text("Добавить") }
            },
            dismissButton = { TextButton(onClick = { addHouseDialog = false }) { Text("Отмена") } },
        )
    }

    // Подтверждение удаления дома
    houseToDelete?.let { house ->
        AlertDialog(
            onDismissRequest = { houseToDelete = null },
            title = { Text("Удалить дом № ${house.label ?: house.apartmentNumber}?") },
            text = { Text("Дом будет убран из списка (данные и история сохранятся в разделе «Удалённые»).") },
            confirmButton = {
                TextButton(onClick = { onDeleteHouse?.invoke(house.id); houseToDelete = null }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { houseToDelete = null }) { Text("Отмена") } },
        )
    }

    // Контекстное меню подъезда
    menuFor?.let { card ->
        DropdownMenu(expanded = true, onDismissRequest = { menuFor = null }) {
            DropdownMenuItem(
                text = { Text("Редактировать") },
                onClick = { menuFor = null; onEditEntrance(card.entrance.id) },
            )
            DropdownMenuItem(
                text = { Text("Удалить подъезд") },
                onClick = { menuFor = null; deleteFor = card },
            )
        }
    }

    // Подтверждение удаления подъезда
    deleteFor?.let { card ->
        AlertDialog(
            onDismissRequest = { deleteFor = null },
            title = { Text("Удалить подъезд № ${card.entrance.entranceNumber}?") },
            text = { Text("Подъезд, его этажи, квартиры и история обходов будут удалены.") },
            confirmButton = {
                TextButton(onClick = { onDeleteEntrance(card.entrance.id); deleteFor = null }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleteFor = null }) { Text("Отмена") } },
        )
    }
}
