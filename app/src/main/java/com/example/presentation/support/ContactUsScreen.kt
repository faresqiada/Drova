package com.example.presentation.support

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.DrovaSupportConfig
import com.example.core.designsystem.AppLanguage
import com.example.core.designsystem.DrovaLanguageManager
import com.example.core.designsystem.DrovaOutlinedButton
import com.example.core.designsystem.DrovaTopBar
import com.example.ui.theme.DrovaBackground
import com.example.ui.theme.DrovaBorder
import com.example.ui.theme.DrovaSurface
import com.example.ui.theme.DrovaTextPrimary
import com.example.ui.theme.DrovaTextSecondary
import com.example.ui.theme.DrovaTurquoise

data class ContactChannel(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val value: String,
    val uri: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val action: String
)

private fun approvedChannels(): List<ContactChannel> = buildList {
    DrovaSupportConfig.supportPhone?.let { phone ->
        val whatsapp = DrovaSupportConfig.whatsappUrl ?: "https://wa.me/${phone.filter { it.isDigit() }}"
        add(
            ContactChannel(
                id = "whatsapp_support",
                labelAr = "واتساب الدعم",
                labelEn = "Support WhatsApp",
                value = phone,
                uri = whatsapp,
                icon = Icons.Default.Chat,
                action = "view"
            )
        )
        add(
            ContactChannel(
                id = "call_support",
                labelAr = "اتصال بالدعم",
                labelEn = "Call support",
                value = phone,
                uri = "tel:$phone",
                icon = Icons.Default.Phone,
                action = "dial"
            )
        )
    }
    DrovaSupportConfig.facebookUrl?.let { url ->
        add(
            ContactChannel(
                id = "facebook",
                labelAr = "Facebook",
                labelEn = "Facebook",
                value = url,
                uri = url,
                icon = Icons.Default.Language,
                action = "view"
            )
        )
    }
    DrovaSupportConfig.instagramUrl?.let { url ->
        add(
            ContactChannel(
                id = "instagram",
                labelAr = "Instagram",
                labelEn = "Instagram",
                value = url,
                uri = url,
                icon = Icons.Default.Language,
                action = "view"
            )
        )
    }
    DrovaSupportConfig.tiktokUsername?.let { handle ->
        add(
            ContactChannel(
                id = "tiktok",
                labelAr = "TikTok: $handle",
                labelEn = "TikTok: $handle",
                value = handle,
                uri = DrovaSupportConfig.tiktokUrl ?: "https://www.tiktok.com/@$handle",
                icon = Icons.Default.Language,
                action = "view"
            )
        )
    }
}

private fun openApprovedChannel(context: Context, channel: ContactChannel) {
    val intent = Intent(
        if (channel.action == "dial") Intent.ACTION_DIAL else Intent.ACTION_VIEW,
        Uri.parse(channel.uri)
    )
    try {
        context.startActivity(Intent.createChooser(intent, channel.labelEn))
    } catch (_: ActivityNotFoundException) {
        // The destination is still correct; avoid crashing if a device has no handler.
    }
}

@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit,
    titleAr: String = "تواصل مع الإدارة",
    titleEn: String = "Contact Administration",
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val context = LocalContext.current
    val channels = approvedChannels()

    androidx.compose.material3.Scaffold(
        modifier = modifier.fillMaxSize().testTag("contact_us_screen"),
        topBar = {
            DrovaTopBar(
                title = if (isAr) titleAr else titleEn,
                onBackClick = onBackClick
            )
        },
        containerColor = DrovaBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DrovaSurface),
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.contact_owner_6315),
                        contentDescription = if (isAr) "صورة مؤسس DROVA" else "DROVA founder photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(480.dp)
                            .testTag("contact_owner_image"),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = DrovaSupportConfig.organizationName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = DrovaTurquoise
                    )
                    Text(
                        text = DrovaSupportConfig.managerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DrovaTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAr) DrovaSupportConfig.descriptionAr else DrovaSupportConfig.descriptionEn,
                        color = DrovaTextSecondary
                    )
                }
            }

            if (channels.isEmpty()) {
                // No contact data was supplied at build time: say so instead of showing dead buttons.
                Text(
                    text = if (isAr) "قنوات التواصل غير متاحة حاليًا."
                    else "Contact channels are not available right now.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = DrovaTextPrimary,
                    modifier = Modifier.testTag("contact_channels_unavailable")
                )
            } else {
                Text(
                    text = if (isAr) "خط دروفا الرسمي ورقم الإدارة تحت أمرك في أي وقت."
                    else "DROVA's official line and the admin number are available any time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DrovaTextSecondary
                )
            }

            channels.forEach { channel ->
                // Phone numbers, URLs and handles are Latin text; isolate them so RTL does not flip them.
                DrovaOutlinedButton(
                    // A raw URL next to an Arabic label reorders on screen, so a link
                    // channel shows its name; the tap still opens the real address.
                    text = when {
                        channel.value.startsWith("http") -> if (isAr) channel.labelAr else channel.labelEn
                        isAr -> "${channel.labelAr}: \u2066${channel.value}\u2069"
                        else -> "${channel.labelEn}: ${channel.value}"
                    },
                    onClick = { openApprovedChannel(context, channel) },
                    leadingIcon = channel.icon,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_channel_${channel.id}")
                )
            }
        }
    }
}
