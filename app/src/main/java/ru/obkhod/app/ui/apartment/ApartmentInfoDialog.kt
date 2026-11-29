package ru.obkhod.app.ui.apartment

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.obkhod.app.data.db.Status
import ru.obkhod.app.data.db.VisitHistoryEntity
import ru.obkhod.app.ui.entrance.statusColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val formatPlain = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
private val weekdays = arrayOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun dialableNumber(text: String): String? {
    val normalized = text.filterNot { it.isWhitespace() || it in "()-" }
    return normalized.takeIf { it.matches(Regex("\\+?[0-9]{5,}")) }
}

fun formatDateTime(ts: Long?): String {
    ts ?: return "Обход не проводился"
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = ts }
    // Calendar.DAY_OF_WEEK: 1 = воскресенье … 7 = суббота → индекс в массиве, начинающемся с Пн
    val weekday = weekdays[(cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7]
    return "$weekday, ${formatPlain.format(Date(ts))}"
}

fun statusLabel(status: Status?): String = when (status) {
    Status.REFUSED -> "Отказ"
    Status.ROUGH_REFUSED -> "Грубый отказ"
    Status.NO_ONE_HOME -> "Нет дома"
    Status.REPEAT -> "Повтор"
    Status.NON_RESIDENTIAL -> "Не жилая"
    Status.CHILD -> "Ребенок один дома"
    Status.NONE, null -> "Без статуса"
}

fun statusLabelByName(name: String?): String =
    name?.let { statusLabel(Status.valueOf(it)) } ?: "Без статуса"

fun eventTypeLabel(type: String): String = when (type) {
    "CORRECTION" -> "Исправление"
    "RESET" -> "Сброс"
    else -> "Посещение"
}

/** Данные инфо-окна квартиры (п. 9 ТЗ). */
data class ApartmentInfo(
    val id: Long,
    val number: Int,
    /** Отображаемый номер (может быть текстовым, «1А»). */
    val label: String,
    val entranceNumber: Int,
    val floorNumber: Int,
    val status: Status,
    val lastVisitAt: Long?,
    val phone: String?,
    val comment: String?,
    val hasVisits: Boolean,
)

/**
 * Информационное окно квартиры: статус, дата обхода, телефон с кнопкой вызова
 * через ACTION_DIAL (без автоматического звонка), комментарий (п. 9).
 */
@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
fun ApartmentInfoDialog(
    info: ApartmentInfo,
    history: List<VisitHistoryEntity> = emptyList(),
    isPrivate: Boolean = false,
    onDismiss: () -> Unit,
    onSaveNote: (String?, String?) -> Unit,
) {
    val context = LocalContext.current
    val noun = if (isPrivate) "Дом" else "Квартира"
    var phoneText by remember { mutableStateOf(info.phone ?: "") }
    var commentText by remember { mutableStateOf(info.comment ?: "") }
    // Просмотр по умолчанию; редактирование — по кнопке-пиктограмме
    var editing by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Заголовок: «Квартира 19» + подзаголовок серым
            Text(
                "$noun ${info.label}",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                "Подъезд ${info.entranceNumber} · Этаж ${info.floorNumber}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Статусная строка
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(
                            statusColor(info.status),
                            androidx.compose.foundation.shape.CircleShape,
                        ),
                )
                Text(
                    statusLabel(info.status),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Последний обход
            Text(
                "Последний обход: ${formatDateTime(info.lastVisitAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (editing) {
                // РЕДАКТИРОВАНИЕ: поля активны
                Text("ТЕЛЕФОН", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { phoneText = it },
                    label = { Text("Номер или пометка") },
                    supportingText = { Text("Цифры — трубка на плитке; текст — перечёркнутая") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("ЗАМЕТКА", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Комментарий") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                // ПРОСМОТР: телефон кликабелен (звонилка), комментарий текстом
                Text("ТЕЛЕФОН", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!phoneText.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // ACTION_DIAL открывает набор номера без совершения звонка (п. 9)
                        Text(
                            phoneText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phoneText)}"))
                                )
                            },
                        )
                        IconButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phoneText)}"))
                                )
                            },
                        ) { Icon(Icons.Default.Call, contentDescription = "Позвонить") }
                    }
                } else {
                    Text(
                        "Не указан",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("ЗАМЕТКА", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (commentText.isBlank()) {
                    Text(
                        "Не указана",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(commentText, style = MaterialTheme.typography.bodyLarge)
                }
            }

            // ИСТОРИЯ — таймлайн
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ИСТОРИЯ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${history.size} " + if (history.size % 10 == 1 && history.size % 100 != 11) "запись" else "записей",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (history.isEmpty()) {
                Text(
                    "Обход не проводился",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                // Таймлайн: вертикальная линия + цветные узлы статусов
                Column {
                    history.forEachIndexed { index, rec ->
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(10.dp)
                                        .background(
                                            statusColor(rec.newStatus?.let { Status.valueOf(it) } ?: Status.NONE),
                                            androidx.compose.foundation.shape.CircleShape,
                                        ),
                                )
                                if (index < history.size - 1) {
                                    Box(
                                        Modifier
                                            .width(2.dp)
                                            .height(34.dp)
                                            .background(MaterialTheme.colorScheme.outline),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.padding(bottom = 12.dp)) {
                                Text(
                                    statusLabelByName(rec.previousStatus) + " → " + statusLabelByName(rec.newStatus),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    formatDateTime(rec.visitDate) + " · " + eventTypeLabel(rec.eventType),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (!editing) {
                // Редактировать — пиктограмма-кнопка на всю ширину
                OutlinedButton(
                    onClick = { editing = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Редактировать")
                }
            } else {
                // Сохранить — применяет и возвращает к просмотру (окно остаётся открытым)
                Button(
                    onClick = {
                        onSaveNote(phoneText.trim().ifBlank { null }, commentText.trim().ifBlank { null })
                        editing = false
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text("Сохранить", style = MaterialTheme.typography.titleMedium) }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/** История посещений квартиры (п. 14): от новых к старым, без перезаписи. */
@Composable
fun HistoryDialog(
    apartmentNumber: String,
    records: List<VisitHistoryEntity>,
    isPrivate: Boolean = false,
    onDismiss: () -> Unit,
) {
    val noun = if (isPrivate) "Дом" else "Квартира"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$noun № $apartmentNumber — история") },
        text = {
            if (records.isEmpty()) {
                Text("Записей нет — обход не проводился")
            } else {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    records.forEach { rec ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(
                                    formatDateTime(rec.visitDate),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Text(
                                    statusLabelByName(rec.previousStatus) + " → " + statusLabelByName(rec.newStatus) +
                                        " · " + eventTypeLabel(rec.eventType),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (!rec.comment.isNullOrBlank()) {
                                    Text(rec.comment!!, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
}
