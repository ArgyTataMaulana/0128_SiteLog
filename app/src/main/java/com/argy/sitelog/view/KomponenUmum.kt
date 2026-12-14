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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.argy.sitelog.R

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.trim().lowercase()) {
        "pending" -> colorResource(R.color.status_pending_bg) to colorResource(R.color.status_pending_text)
        "approved", "completed" -> colorResource(R.color.status_approved_bg) to colorResource(R.color.status_approved_text)
        "rejected" -> colorResource(R.color.status_rejected_bg) to colorResource(R.color.status_rejected_text)
        "ongoing", "in progress", "planning", "supervisor", "crew" ->
            colorResource(R.color.status_info_bg) to colorResource(R.color.status_info_text)
        else -> colorResource(R.color.status_info_bg) to colorResource(R.color.sitelog_navy)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(
                horizontal = dimensionResource(R.dimen.padding_small) + 2.dp,
                vertical = dimensionResource(R.dimen.padding_extra_small)
            ),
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
    confirmText: String = stringResource(R.string.hapus),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_large)),
        containerColor = colorResource(R.color.sitelog_surface),
        properties = DialogProperties(decorFitsSystemWindows = false),
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.sitelog_text_primary)
            )
        },
        text = {
            Text(
                text = message,
                color = colorResource(R.color.sitelog_text_secondary)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.status_rejected_text),
                    contentColor = colorResource(R.color.white)
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.batal),
                    color = colorResource(R.color.sitelog_text_secondary)
                )
            }
        }
    )
}

@Composable
fun TampilanMemuat(
    pesan: String = stringResource(R.string.loading),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = colorResource(R.color.sitelog_navy),
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.sitelog_text_secondary)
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
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Inbox,
            contentDescription = null,
            tint = colorResource(R.color.sitelog_text_secondary),
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.sitelog_text_primary),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
        Text(
            text = deskripsi,
            style = MaterialTheme.typography.bodySmall,
            color = colorResource(R.color.sitelog_text_secondary),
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
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = colorResource(R.color.status_rejected_text),
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.sitelog_text_primary),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
        OutlinedButton(onClick = onCobaLagi) {
            Text(
                text = stringResource(R.string.coba_lagi),
                color = colorResource(R.color.sitelog_navy)
            )
        }
    }
}
