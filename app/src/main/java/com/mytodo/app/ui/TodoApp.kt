package com.mytodo.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mytodo.app.Filter
import com.mytodo.app.TodoViewModel
import com.mytodo.app.data.Priority
import com.mytodo.app.data.Status
import com.mytodo.app.data.Task
import com.mytodo.app.util.JalaliCalendar
import com.mytodo.app.util.Jalali
import com.mytodo.app.util.fa
import com.mytodo.app.util.jalaliLong
import com.mytodo.app.util.jalaliShort
import java.time.LocalDate

private val GreenOk = Color(0xFF2E7D32)
private val RedBad = Color(0xFFC62828)
private val Orange = Color(0xFFEF6C00)

private fun priorityColor(p: Int) = when (p) {
    Priority.HIGH -> Color(0xFFF44336)
    Priority.LOW -> Color(0xFF4CAF50)
    else -> Color(0xFFFF9800)
}

private fun priorityLabel(p: Int) = when (p) {
    Priority.HIGH -> "زیاد"
    Priority.LOW -> "کم"
    else -> "متوسط"
}

private fun statusLabel(s: Int) = when (s) {
    Status.DONE -> "انجام شد"
    Status.NOT_DONE -> "انجام نشد"
    else -> "در انتظار"
}

private fun dueText(epochDay: Long): String {
    val today = LocalDate.now().toEpochDay()
    val d = LocalDate.ofEpochDay(epochDay)
    val diff = epochDay - today
    val rel = when {
        diff == 0L -> " (امروز)"
        diff == 1L -> " (فردا)"
        diff == -1L -> " (دیروز)"
        diff > 1 -> " (${diff.toInt().fa()} روز دیگر)"
        else -> " (${(-diff).toInt().fa()} روز گذشته)"
    }
    return d.jalaliShort() + rel
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(vm: TodoViewModel = viewModel()) {
    val tasks by vm.visible.collectAsState()
    val all by vm.all.collectAsState()
    val filter by vm.filter.collectAsState()
    val query by vm.query.collectAsState()

    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Task?>(null) }
    var resultFor by remember { mutableStateOf<Pair<Task, Int>?>(null) }
    var deleting by remember { mutableStateOf<Task?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val pendingCount = all.count { it.status == Status.PENDING }
    val doneCount = all.count { it.status == Status.DONE }
    val notDoneCount = all.count { it.status == Status.NOT_DONE }
    val today = LocalDate.now()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("کارهای من", fontWeight = FontWeight.Bold)
                        Text(today.jalaliLong(), style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    if (doneCount > 0) {
                        TextButton(onClick = { confirmClear = true }) { Text("پاک‌کردن انجام‌شده‌ها") }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "کار جدید")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                placeholder = { Text("جستجو در کارها") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Filter.values().forEach { f ->
                    val count = when (f) {
                        Filter.ALL -> all.size
                        Filter.PENDING -> pendingCount
                        Filter.DONE -> doneCount
                        Filter.NOT_DONE -> notDoneCount
                    }
                    FilterChip(
                        selected = filter == f,
                        onClick = { vm.filter.value = f },
                        label = { Text("${f.label} (${count.fa()})") }
                    )
                }
            }

            if (tasks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (all.isEmpty()) "هنوز کاری ننوشتی.\nبا دکمه + اولین کار را اضافه کن." else "کاری پیدا نشد.",
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tasks, key = { it.id }) { t ->
                        TaskCard(
                            task = t,
                            onOpen = { resultFor = t to t.status },
                            onDone = { resultFor = t to Status.DONE },
                            onNotDone = { resultFor = t to Status.NOT_DONE },
                            onEdit = { editing = t; showEditor = true },
                            onDelete = { deleting = t }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorDialog(
            task = editing,
            onSave = { vm.save(it); showEditor = false },
            onDismiss = { showEditor = false }
        )
    }

    resultFor?.let { (t, initial) ->
        ResultDialog(
            task = t,
            initialStatus = initial,
            onConfirm = { status, note -> vm.setStatus(t, status, note); resultFor = null },
            onDismiss = { resultFor = null }
        )
    }

    deleting?.let { t ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("حذف کار") },
            text = { Text("«${t.title}» حذف شود؟") },
            confirmButton = { TextButton(onClick = { vm.delete(t); deleting = null }) { Text("حذف", color = RedBad) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("انصراف") } }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("پاک‌کردن انجام‌شده‌ها") },
            text = { Text("همه کارهای «انجام شد» حذف شوند؟") },
            confirmButton = { TextButton(onClick = { vm.clearDone(); confirmClear = false }) { Text("پاک کن", color = RedBad) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun TaskCard(
    task: Task,
    onOpen: () -> Unit,
    onDone: () -> Unit,
    onNotDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    val overdue = task.status == Status.PENDING && task.dueEpochDay != null && task.dueEpochDay < today
    val statusColor = when (task.status) {
        Status.DONE -> GreenOk
        Status.NOT_DONE -> RedBad
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier.width(6.dp).fillMaxHeight().background(priorityColor(task.priority))
            )
            Column(Modifier.padding(12.dp).weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.status == Status.DONE) TextDecoration.LineThrough else null,
                    color = if (task.status == Status.DONE) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.onSurface
                )
                if (task.details.isNotBlank()) {
                    Text(
                        task.details,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(statusLabel(task.status), color = statusColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("اولویت: ${priorityLabel(task.priority)}", style = MaterialTheme.typography.labelMedium)
                }
                if (task.dueEpochDay != null) {
                    Text(
                        "سررسید: ${dueText(task.dueEpochDay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (overdue) RedBad else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (overdue) FontWeight.Bold else FontWeight.Normal
                    )
                }
                if (task.status != Status.PENDING && task.finishedAt != null) {
                    val fin = java.time.Instant.ofEpochMilli(task.finishedAt)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    Text("تاریخ ثبت نتیجه: ${fin.jalaliShort()}", style = MaterialTheme.typography.labelSmall)
                }
                if (task.resultNote.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "توضیح: ${task.resultNote}",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = statusColor
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onDone) { Icon(Icons.Default.Check, "انجام شد", tint = GreenOk) }
                    IconButton(onClick = onNotDone) { Icon(Icons.Default.Close, "انجام نشد", tint = RedBad) }
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "ویرایش") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "حذف") }
                }
            }
        }
    }
}

@Composable
private fun ResultDialog(
    task: Task,
    initialStatus: Int,
    onConfirm: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var status by remember { mutableIntStateOf(initialStatus) }
    var note by remember { mutableStateOf(task.resultNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(task.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Status.DONE, Status.NOT_DONE, Status.PENDING).forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(statusLabel(s)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            when (status) {
                                Status.DONE -> "توضیح (چه کاری انجام شد؟)"
                                Status.NOT_DONE -> "توضیح (چرا انجام نشد؟)"
                                else -> "توضیح"
                            }
                        )
                    },
                    minLines = 3
                )
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(status, note) }) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun TaskEditorDialog(
    task: Task?,
    onSave: (Task) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var details by remember { mutableStateOf(task?.details ?: "") }
    var priority by remember { mutableIntStateOf(task?.priority ?: Priority.MEDIUM) }
    var due by remember { mutableStateOf(task?.dueEpochDay?.let { LocalDate.ofEpochDay(it) }) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "کار جدید" else "ویرایش کار") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان کار") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("جزئیات (اختیاری)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("اولویت", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Priority.LOW, Priority.MEDIUM, Priority.HIGH).forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(priorityLabel(p)) })
                    }
                }
                Text("تاریخ سررسید", style = MaterialTheme.typography.labelLarge)
                FilledTonalButton(onClick = { showPicker = true }) {
                    Text(due?.jalaliLong() ?: "انتخاب تاریخ شمسی")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { due = LocalDate.now() }, label = { Text("امروز") })
                    AssistChip(onClick = { due = LocalDate.now().plusDays(1) }, label = { Text("فردا") })
                    if (due != null) {
                        AssistChip(onClick = { due = null }, label = { Text("بدون تاریخ") })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    val base = task ?: Task(title = "")
                    onSave(
                        base.copy(
                            title = title.trim(),
                            details = details.trim(),
                            priority = priority,
                            dueEpochDay = due?.toEpochDay()
                        )
                    )
                }
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )

    if (showPicker) {
        JalaliPickerDialog(
            initial = due,
            onPick = { due = it; showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun JalaliPickerDialog(
    initial: LocalDate?,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val start = JalaliCalendar.toJalali(initial ?: LocalDate.now())
    var y by remember { mutableIntStateOf(start.year) }
    var m by remember { mutableIntStateOf(start.month) }
    var d by remember { mutableIntStateOf(start.day) }

    val maxDay = JalaliCalendar.daysInMonth(y, m)
    val day = minOf(d, maxDay)
    val preview = JalaliCalendar.toGregorian(Jalali(y, m, day))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب تاریخ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(preview.jalaliLong(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Stepper(
                    label = "سال", value = y.fa(),
                    onMinus = { if (y > 1380) y-- },
                    onPlus = { if (y < 1450) y++ }
                )
                Stepper(
                    label = "ماه", value = JalaliCalendar.monthNames[m - 1],
                    onMinus = { m = if (m == 1) 12 else m - 1 },
                    onPlus = { m = if (m == 12) 1 else m + 1 }
                )
                Stepper(
                    label = "روز", value = day.fa(),
                    onMinus = { d = if (day == 1) maxDay else day - 1 },
                    onPlus = { d = if (day >= maxDay) 1 else day + 1 }
                )
                TextButton(onClick = {
                    val t = JalaliCalendar.toJalali(LocalDate.now())
                    y = t.year; m = t.month; d = t.day
                }) { Text("برو به امروز") }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(preview) }) { Text("تأیید") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun Stepper(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, Modifier.width(44.dp))
        FilledTonalButton(onClick = onMinus, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(48.dp)) { Text("−") }
        Text(value, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        FilledTonalButton(onClick = onPlus, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(48.dp)) { Text("+") }
    }
}
