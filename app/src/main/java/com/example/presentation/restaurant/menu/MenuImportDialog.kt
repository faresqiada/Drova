package com.example.presentation.restaurant.menu

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.designsystem.*
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.ui.theme.*

/**
 * Adds a whole menu at once: the owner pastes the lines or picks a text/CSV file, sees how many
 * items were understood, then confirms. Single-item adding stays on the menu tab.
 */
@Composable
fun MenuImportDialog(
    restaurantViewModel: RestaurantViewModel,
    onDismiss: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val context = LocalContext.current
    var rawText by remember { mutableStateOf("") }
    var defaultCategory by remember { mutableStateOf(if (isAr) "عام" else "General") }
    var fileError by remember { mutableStateOf<String?>(null) }

    val parsed = remember(rawText, defaultCategory) {
        MenuTextParser.parse(rawText, defaultCategory.trim().ifBlank { "عام" })
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text.isNullOrBlank()) {
                fileError = if (isAr) "الملف فاضي" else "The file is empty"
            } else {
                rawText = text
                fileError = null
            }
        } catch (_: Exception) {
            fileError = if (isAr) "تعذر قراءة الملف" else "Could not read the file"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .testTag("menu_import_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = DrovaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    text = if (isAr) "استيراد المنيو كله" else "Import the whole menu",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaTextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr)
                        "كل صنف في سطر: الاسم | السعر | القسم. القسم اختياري — لو مكتوبش هياخد القسم الافتراضي."
                    else
                        "One item per line: name | price | category. The category is optional and falls back to the default below.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaTextSecondary,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { filePicker.launch("*/*") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_import_pick_file"),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = DrovaTurquoise)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "اختار ملف (txt أو csv)" else "Choose a file (txt or csv)")
                }
                fileError?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(it, color = DrovaError, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp))
                }

                Spacer(modifier = Modifier.height(12.dp))
                DrovaTextField(
                    value = defaultCategory,
                    onValueChange = { defaultCategory = it },
                    label = if (isAr) "القسم الافتراضي" else "Default category",
                    testTag = "menu_import_default_category"
                )
                Spacer(modifier = Modifier.height(12.dp))
                DrovaTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = if (isAr) "الصق المنيو هنا" else "Paste the menu here",
                    singleLine = false,
                    testTag = "menu_import_text"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isAr) "اتفهم ${parsed.size} صنف" else "${parsed.size} items understood",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (parsed.isEmpty()) DrovaTextSecondary else DrovaTurquoise
                    )
                )
                parsed.take(5).forEach { item ->
                    Text(
                        text = "• ${item.name} — ${drovaPrice(item.price)} — ${item.category}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                DrovaSecondaryButton(
                    text = if (isAr) "أضف ${parsed.size} صنف للمنيو" else "Add ${parsed.size} items",
                    onClick = {
                        restaurantViewModel.importMenuItems(parsed)
                        onDismiss()
                    },
                    enabled = parsed.isNotEmpty(),
                    testTag = "menu_import_confirm"
                )
                Spacer(modifier = Modifier.height(8.dp))
                DrovaOutlinedButton(
                    text = if (isAr) "إلغاء" else "Cancel",
                    onClick = onDismiss,
                    testTag = "menu_import_cancel"
                )
            }
        }
    }
}
