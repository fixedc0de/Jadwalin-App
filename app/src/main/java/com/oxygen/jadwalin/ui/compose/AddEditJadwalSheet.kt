package com.oxygen.jadwalin.ui.compose

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oxygen.jadwalin.data.local.CategoryItem
import com.oxygen.jadwalin.data.local.JadwalEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditJadwalSheet(
    jadwalToEdit: JadwalEntity? = null,
    categories: List<CategoryItem>,
    defaultReminderMinutes: Int = 30,
    onDismiss: () -> Unit,
    onSave: (JadwalEntity) -> Unit,
    onAddCategory: (String, String) -> Unit
) {
    val context = LocalContext.current
    val colors = JadwalinTheme.colors
    val scrollState = rememberScrollState()

    var judul by remember { mutableStateOf(jadwalToEdit?.judul ?: "") }
    var deskripsi by remember { mutableStateOf(jadwalToEdit?.deskripsi ?: "") }
    var lokasi by remember { mutableStateOf(jadwalToEdit?.lokasi ?: "") }
    var selectedKategori by remember { mutableStateOf(jadwalToEdit?.kategori ?: categories.firstOrNull()?.name ?: "Kuliah") }
    var isReminderActive by remember { mutableStateOf((jadwalToEdit?.menitSebelumnya ?: defaultReminderMinutes) > 0) }
    var selectedHari by remember { mutableIntStateOf(jadwalToEdit?.hariDalamMinggu ?: -1) }

    val cal = remember {
        Calendar.getInstance().apply {
            if (jadwalToEdit != null) {
                try {
                    val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(jadwalToEdit.waktu_mulai)
                    if (date != null) time = date
                } catch (_: Exception) {}
            }
        }
    }

    var selectedYear by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(cal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(cal.get(Calendar.DAY_OF_MONTH)) }
    var selectedHour by remember { mutableIntStateOf(cal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(cal.get(Calendar.MINUTE)) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showRecurringDialog by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")) }
    val formattedDateText = remember(selectedYear, selectedMonth, selectedDay) {
        val tempCal = Calendar.getInstance().apply {
            set(selectedYear, selectedMonth, selectedDay)
        }
        dateFormat.format(tempCal.time)
    }

    val formattedTimeText = remember(selectedHour, selectedMinute) {
        String.format(Locale.US, "%02d:%02d WIB", selectedHour, selectedMinute)
    }

    val itemsUlangi = remember {
        arrayOf("Jangan Pernah", "Setiap Minggu", "Setiap Senin", "Setiap Selasa", "Setiap Rabu", "Setiap Kamis", "Setiap Jumat", "Setiap Sabtu")
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name, colorHex ->
                onAddCategory(name, colorHex)
                selectedKategori = name
                showAddCategoryDialog = false
            }
        )
    }

    if (showRecurringDialog) {
        AlertDialog(
            onDismissRequest = { showRecurringDialog = false },
            title = { Text("Ulangi Jadwal", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    itemsUlangi.forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedHari = index - 1
                                    showRecurringDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedHari == index - 1),
                                onClick = {
                                    selectedHari = index - 1
                                    showRecurringDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRecurringDialog = false }) {
                    Text("Batal", color = colors.primary)
                }
            },
            containerColor = colors.cardBackground
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (jadwalToEdit == null) "Tambah Jadwal Baru" else "Edit Jadwal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = colors.textHint)
                }
            }

            // Input Judul
            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text("Judul Agenda") },
                placeholder = { Text("Contoh: Rapat Proyek Kampus") },
                modifier = Modifier.fillMaxWidth(),
                shape = JadwalinShapes.Input,
                leadingIcon = { Icon(Icons.Rounded.Title, null, tint = colors.primary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.divider
                ),
                singleLine = true
            )

            // Input Deskripsi
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi / Catatan (Opsional)") },
                placeholder = { Text("Tambahkan catatan atau detail acara...") },
                modifier = Modifier.fillMaxWidth(),
                shape = JadwalinShapes.Input,
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, null, tint = colors.primary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.divider
                ),
                maxLines = 3
            )

            // Input Lokasi
            OutlinedTextField(
                value = lokasi,
                onValueChange = { lokasi = it },
                label = { Text("Lokasi / Link (Opsional)") },
                placeholder = { Text("Contoh: Ruang 301 / Zoom Meeting") },
                modifier = Modifier.fillMaxWidth(),
                shape = JadwalinShapes.Input,
                leadingIcon = { Icon(Icons.Rounded.Place, null, tint = colors.primary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.divider
                ),
                singleLine = true
            )

            // Tanggal & Waktu Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selector Tanggal
                Surface(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                selectedYear = y
                                selectedMonth = m
                                selectedDay = d
                            },
                            selectedYear, selectedMonth, selectedDay
                        ).show()
                    },
                    color = colors.pillBackground,
                    shape = JadwalinShapes.Input,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CalendarToday, null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Tanggal", fontSize = 10.sp, color = colors.textHint)
                            Text(formattedDateText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                    }
                }

                // Selector Waktu
                Surface(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                selectedHour = h
                                selectedMinute = m
                            },
                            selectedHour, selectedMinute, true
                        ).show()
                    },
                    color = colors.pillBackground,
                    shape = JadwalinShapes.Input,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Schedule, null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Waktu", fontSize = 10.sp, color = colors.textHint)
                            Text(formattedTimeText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                    }
                }
            }

            // Kategori Chips Picker
            Column {
                Text(
                    text = "PILIH KATEGORI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textHint,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(categories) { cat ->
                        val isSelected = (selectedKategori.equals(cat.name, ignoreCase = true))
                        val catColor = parseColorHex(cat.colorHex, colors.primary)

                        Surface(
                            onClick = { selectedKategori = cat.name },
                            color = if (isSelected) catColor else colors.pillBackground,
                            shape = CircleShape,
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, colors.divider)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) Color.White else catColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else colors.textPrimary
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            onClick = { showAddCategoryDialog = true },
                            color = colors.primary.copy(alpha = 0.1f),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.primary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+ Baru",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                            }
                        }
                    }
                }
            }

            // Opsi Pengulangan (Recurring)
            Surface(
                onClick = { showRecurringDialog = true },
                color = colors.pillBackground,
                shape = JadwalinShapes.Input,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Repeat, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Ulangi Jadwal", fontSize = 11.sp, color = colors.textHint)
                            Text(
                                text = itemsUlangi.getOrElse(selectedHari + 1) { "Jangan Pernah" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = colors.textHint)
                }
            }

            // Switch Pengingat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Aktifkan Alarm Pengingat", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Bunyikan alarm (${defaultReminderMinutes}m sebelumnya)", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
                Switch(
                    checked = isReminderActive,
                    onCheckedChange = { isReminderActive = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.primary)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tombol Simpan
            Button(
                onClick = {
                    val saveCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.MONTH, selectedMonth)
                        set(Calendar.DAY_OF_MONTH, selectedDay)
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)

                        if (selectedHari != -1) {
                            val targetDay = selectedHari + 1
                            while (get(Calendar.DAY_OF_WEEK) != targetDay) {
                                add(Calendar.DAY_OF_YEAR, 1)
                            }
                            if (timeInMillis < System.currentTimeMillis()) {
                                add(Calendar.WEEK_OF_YEAR, 1)
                            }
                        } else {
                            val now = Calendar.getInstance()
                            val isToday = (selectedYear == now.get(Calendar.YEAR) && selectedMonth == now.get(Calendar.MONTH) && selectedDay == now.get(Calendar.DAY_OF_MONTH))
                            if (isToday && timeInMillis < System.currentTimeMillis()) {
                                add(Calendar.DAY_OF_YEAR, 1)
                            }
                        }
                    }

                    val isoString = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(saveCal.time)
                    val id = jadwalToEdit?.id ?: (System.currentTimeMillis() % 1000000000).toInt()

                    val updatedJadwal = JadwalEntity(
                        id = id,
                        judul = judul.trim().ifEmpty { "Jadwal" },
                        deskripsi = deskripsi.trim().ifEmpty { null },
                        waktu_mulai = isoString,
                        kategori = selectedKategori,
                        lokasi = lokasi.trim().ifEmpty { null },
                        is_active = true,
                        isRecurring = (selectedHari != -1),
                        hariDalamMinggu = selectedHari,
                        menitSebelumnya = if (isReminderActive) defaultReminderMinutes else 0
                    )

                    onSave(updatedJadwal)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = JadwalinShapes.Button,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
            ) {
                Text("Simpan Jadwal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, colorHex: String) -> Unit
) {
    var categoryName by remember { mutableStateOf("") }
    val colorPalette = remember {
        listOf("#6366F1", "#0EA5E9", "#F59E0B", "#10B981", "#EC4899", "#8B5CF6", "#EF4444", "#14B8A6")
    }
    var selectedColorHex by remember { mutableStateOf(colorPalette.first()) }
    val colors = JadwalinTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Kategori Baru", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    label = { Text("Nama Kategori") },
                    placeholder = { Text("Contoh: Olahraga / Ibadah") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = JadwalinShapes.Input,
                    singleLine = true
                )

                Text("Pilih Warna Tag:", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colorPalette.forEach { hex ->
                        val isSelected = (selectedColorHex.equals(hex, ignoreCase = true))
                        val parsedColor = parseColorHex(hex, colors.primary)

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                                .clickable { selectedColorHex = hex }
                                .then(
                                    if (isSelected) Modifier.border(2.dp, colors.textPrimary, CircleShape) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (categoryName.trim().isNotEmpty()) {
                        onConfirm(categoryName.trim(), selectedColorHex)
                    }
                },
                enabled = categoryName.trim().isNotEmpty()
            ) {
                Text("Tambah", color = colors.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = colors.textSecondary)
            }
        },
        containerColor = colors.cardBackground
    )
}

fun parseColorHex(hex: String?, fallback: Color): Color {
    if (hex.isNullOrEmpty()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
