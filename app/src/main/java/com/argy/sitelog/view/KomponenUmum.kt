package com.argy.sitelog.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argy.sitelog.ui.theme.SiteLogNavy
import com.argy.sitelog.ui.theme.SiteLogTextPrimary
import com.argy.sitelog.ui.theme.SiteLogTextSecondary
import com.argy.sitelog.ui.theme.StatusApprovedBg
import com.argy.sitelog.ui.theme.StatusApprovedText
import com.argy.sitelog.ui.theme.StatusInfoBg
import com.argy.sitelog.ui.theme.StatusInfoText
import com.argy.sitelog.ui.theme.StatusPendingBg
import com.argy.sitelog.ui.theme.StatusPendingText
import com.argy.sitelog.ui.theme.StatusRejectedBg
import com.argy.sitelog.ui.theme.StatusRejectedText

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.trim().lowercase()) {
        "pending" -> StatusPendingBg to StatusPendingText
        "approved", "completed" -> StatusApprovedBg to StatusApprovedText
        "rejected" -> StatusRejectedBg to StatusRejectedText
        "ongoing", "in progress", "planning", "supervisor", "crew" -> StatusInfoBg to StatusInfoText
        else -> StatusInfoBg to SiteLogNavy
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DialogKonfirmasiHapus(
    title: String,
    message: String,
    confirmText: String = "Hapus",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = SiteLogTextPrimary
            )
        },
        text = {
            Text(
                text = message,
                color = SiteLogTextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusRejectedText,
                    contentColor = Color.White
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = SiteLogTextSecondary)
            }
        }
    )
}

@Composable
fun TampilanMemuat(
    pesan: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = SiteLogNavy,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = SiteLogTextSecondary
        )
    }
}

@Composable
fun TampilanKosong(
    judul: String,
    deskripsi: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Inbox,
            contentDescription = null,
            tint = SiteLogTextSecondary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = SiteLogTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = deskripsi,
            style = MaterialTheme.typography.bodySmall,
            color = SiteLogTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TampilanError(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = StatusRejectedText,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = SiteLogTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(onClick = onCobaLagi) {
            Text("Coba Lagi", color = SiteLogNavy)
        }
    }
}
