package com.example.onlinemusem.presentation.component

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    onDismiss: () -> Unit,
    onApplyFilters: (Boolean?, Boolean?) -> Unit,  // hasImages, isOnView
    modifier: Modifier = Modifier
) {
    var hasImagesFilter by remember { mutableStateOf(false) }
    var isOnViewFilter by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фильтры") },
        text = {
            Column {
                Text(
                    text = "Показать только:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Фильтр по изображениям
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("С изображениями")
                    Checkbox(
                        checked = hasImagesFilter,
                        onCheckedChange = { hasImagesFilter = it }
                    )
                }

                // Фильтр по экспонированию
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Экспонируемые сейчас")
                    Checkbox(
                        checked = isOnViewFilter,
                        onCheckedChange = { isOnViewFilter = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyFilters(
                        if (hasImagesFilter) true else null,
                        if (isOnViewFilter) true else null
                    )
                    onDismiss()
                }
            ) {
                Icon(Icons.Default.Check, "Применить")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Применить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}