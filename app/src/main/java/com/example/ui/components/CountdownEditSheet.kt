package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.home.CountdownCalculator
import com.example.data.settings.CountdownItemConfig
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted

private val SheetBg = Color(0xFF21091B)
private val FieldBg = Color(0xFF180815)
private val FieldBorder = Color(0xFF5D2143)
private val PinkAccent = Color(0xFFFF5CAB)
private val PinkTitle = Color(0xFFFF76B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountdownEditSheet(
    initialConfig: CountdownItemConfig,
    onDismiss: () -> Unit,
    onSave: (name: String, month: Int, day: Int, hour: Int, minute: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember(initialConfig) { mutableStateOf(initialConfig.name) }
    var selectedMonth by remember(initialConfig) { mutableIntStateOf(initialConfig.month.coerceIn(1, 12)) }
    var selectedDay by remember(initialConfig) {
        mutableIntStateOf(
            initialConfig.day.coerceIn(1, CountdownCalculator.maxDaysInMonth(initialConfig.month)),
        )
    }
    var selectedHour by remember(initialConfig) { mutableIntStateOf(initialConfig.hour.coerceIn(0, 23)) }
    var selectedMinute by remember(initialConfig) { mutableIntStateOf(initialConfig.minute.coerceIn(0, 59)) }

    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetBg,
        contentColor = MagentaText,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6E2950)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 28.dp),
        ) {
            Text(
                text = "Atur hitung mundur",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                color = PinkTitle,
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Nama",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE7CEDB),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 32) nameInput = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = initialConfig.name,
                        color = MagentaTextMuted.copy(alpha = 0.7f),
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = FieldBg,
                    unfocusedContainerColor = FieldBg,
                    focusedBorderColor = PinkAccent,
                    unfocusedBorderColor = FieldBorder,
                    focusedTextColor = MagentaText,
                    unfocusedTextColor = MagentaText,
                    cursorColor = PinkAccent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("countdown_name_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Tanggal",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE7CEDB),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = FieldBg,
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showDateDialog = true }
                    .testTag("countdown_date_field"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = CountdownCalculator.formatMonthDay(selectedMonth, selectedDay),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MagentaText,
                    )
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = "Pilih tanggal",
                        tint = PinkTitle.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Jam",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE7CEDB),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = FieldBg,
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showTimeDialog = true }
                    .testTag("countdown_time_field"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = CountdownCalculator.formatHourMinute(selectedHour, selectedMinute),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MagentaText,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Pilih jam",
                        tint = PinkTitle.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val buttonShape = RoundedCornerShape(16.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = buttonShape,
                        ambientColor = PinkAccent,
                        spotColor = PinkAccent,
                    )
                    .clip(buttonShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF0509A), Color(0xFFB7157D)),
                        ),
                    )
                    .border(1.2.dp, Color(0xFFFF8BC5), buttonShape)
                    .clickable {
                        onSave(
                            nameInput.trim().ifBlank { initialConfig.name },
                            selectedMonth,
                            selectedDay,
                            selectedHour,
                            selectedMinute,
                        )
                    }
                    .testTag("countdown_save_button"),
            ) {
                Text(
                    text = "Simpan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                )
            }
        }
    }

    if (showDateDialog) {
        MonthDayPickerDialog(
            initialMonth = selectedMonth,
            initialDay = selectedDay,
            onDismiss = { showDateDialog = false },
            onConfirm = { month, day ->
                selectedMonth = month
                selectedDay = day
                showDateDialog = false
            },
        )
    }

    if (showTimeDialog) {
        val timeState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            containerColor = SheetBg,
            titleContentColor = PinkTitle,
            textContentColor = MagentaText,
            title = {
                Text(
                    text = "Pilih jam",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            },
            text = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TimePicker(
                        state = timeState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = FieldBg,
                            selectorColor = PinkAccent,
                            containerColor = SheetBg,
                            periodSelectorBorderColor = FieldBorder,
                            clockDialSelectedContentColor = Color.White,
                            clockDialUnselectedContentColor = MagentaText,
                            timeSelectorSelectedContainerColor = Color(0xFF4A1434),
                            timeSelectorUnselectedContainerColor = FieldBg,
                            timeSelectorSelectedContentColor = PinkTitle,
                            timeSelectorUnselectedContentColor = MagentaText,
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timeState.hour
                        selectedMinute = timeState.minute
                        showTimeDialog = false
                    },
                    modifier = Modifier.testTag("countdown_time_confirm"),
                ) {
                    Text("Pilih", color = PinkAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) {
                    Text("Batal", color = MagentaTextMuted)
                }
            },
        )
    }
}

@Composable
private fun MonthDayPickerDialog(
    initialMonth: Int,
    initialDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (month: Int, day: Int) -> Unit,
) {
    var pickedMonth by remember { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    var pickedDay by remember {
        mutableIntStateOf(initialDay.coerceIn(1, CountdownCalculator.maxDaysInMonth(initialMonth)))
    }
    val maxDay = CountdownCalculator.maxDaysInMonth(pickedMonth)
    val months = CountdownCalculator.monthNames()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SheetBg,
        titleContentColor = PinkTitle,
        textContentColor = MagentaText,
        title = {
            Column {
                Text(
                    text = "Pilih tanggal",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = CountdownCalculator.formatMonthDay(pickedMonth, pickedDay),
                    fontSize = 14.sp,
                    color = MagentaText,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "Bulan",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MagentaTextMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))

                months.chunked(2).forEachIndexed { rowIdx, rowMonths ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    ) {
                        rowMonths.forEachIndexed { colIdx, monthLabel ->
                            val monthNumber = rowIdx * 2 + colIdx + 1
                            val isSelected = pickedMonth == monthNumber
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) PinkAccent.copy(alpha = 0.28f) else FieldBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) PinkAccent else FieldBorder,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable {
                                        pickedMonth = monthNumber
                                        val newMax = CountdownCalculator.maxDaysInMonth(monthNumber)
                                        if (pickedDay > newMax) {
                                            pickedDay = newMax
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("month_option_$monthNumber"),
                            ) {
                                Text(
                                    text = monthLabel,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MagentaText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Tanggal",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MagentaTextMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))

                val days = (1..maxDay).toList()
                days.chunked(7).forEach { weekDays ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                    ) {
                        weekDays.forEach { dayNum ->
                            val isSelected = pickedDay == dayNum
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PinkAccent else Color.Transparent)
                                    .clickable { pickedDay = dayNum }
                                    .testTag("day_option_$dayNum"),
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MagentaText,
                                )
                            }
                        }
                        repeat(7 - weekDays.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(pickedMonth, pickedDay) },
                modifier = Modifier.testTag("countdown_date_confirm"),
            ) {
                Text("Pilih", color = PinkAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MagentaTextMuted)
            }
        },
    )
}
