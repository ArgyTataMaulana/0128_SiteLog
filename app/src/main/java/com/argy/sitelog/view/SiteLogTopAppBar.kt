package com.argy.sitelog.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argy.sitelog.ui.theme.SiteLogBorder
import com.argy.sitelog.ui.theme.SiteLogNavy
import com.argy.sitelog.ui.theme.SiteLogOrange
import com.argy.sitelog.ui.theme.SiteLogSurface
import com.argy.sitelog.ui.theme.SiteLogTextPrimary
import com.argy.sitelog.ui.theme.SiteLogTextSecondary
import com.argy.sitelog.ui.theme.StatusRejectedText

enum class OpsiUnggahCepat(val label: String) {
    KAMERA("Ambil Foto (Kamera Belakang)"),
    GALERI("Pilih dari Galeri"),
    INSIDENTAL("Laporan Insidental")
}

data class NavBarItemSpec(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun SiteLogTopAppBar(
    title: String = "SiteLog",
    subtitle: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onProfileClick: (() -> Unit)? = null
) {
    Surface(
        color = SiteLogNavy,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onProfileClick != null) {
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Profil dan Keluar",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SiteLogBottomBar(
    role: String,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onQuickUpload: (OpsiUnggahCepat?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showUploadPopup by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SiteLogSurface,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = SiteLogBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (role.equals("SUPERVISOR", ignoreCase = true)) {
                    val items = listOf(
                        NavBarItemSpec("proyek", "Proyek", Icons.Filled.Folder),
                        NavBarItemSpec("tim_crew", "Tim Crew", Icons.Filled.Groups),
                        NavBarItemSpec("verifikasi", "Verifikasi", Icons.Filled.CheckCircle),
                        NavBarItemSpec("laporan", "Laporan", Icons.Filled.Description)
                    )
                    items.forEach { item ->
                        NavTabItem(
                            item = item,
                            selected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    val leftItems = listOf(
                        NavBarItemSpec("proyek", "Proyek Saya", Icons.Filled.Folder),
                        NavBarItemSpec("tugas_crew", "Tugas", Icons.Filled.TaskAlt)
                    )
                    val rightItems = listOf(
                        NavBarItemSpec("dokumentasi_crew", "Dokumentasi", Icons.Filled.PhotoLibrary),
                        NavBarItemSpec("profil", "Profil", Icons.Filled.Person)
                    )

                    leftItems.forEach { item ->
                        NavTabItem(
                            item = item,
                            selected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Tombol tengah highlight oranye khusus Crew: tap = buka Unggah, tekan lama = pop-up 3 opsi cepat
                    Box(
                        modifier = Modifier.weight(1.1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = { onQuickUpload(null) },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        showUploadPopup = true
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(SiteLogOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Unggah Bukti Foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Unggah",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SiteLogOrange,
                                maxLines = 1
                            )
                        }

                        DropdownMenu(
                            expanded = showUploadPopup,
                            onDismissRequest = { showUploadPopup = false },
                            modifier = Modifier.background(SiteLogSurface)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = OpsiUnggahCepat.KAMERA.label,
                                        color = SiteLogTextPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = SiteLogNavy
                                    )
                                },
                                onClick = {
                                    showUploadPopup = false
                                    onQuickUpload(OpsiUnggahCepat.KAMERA)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = OpsiUnggahCepat.GALERI.label,
                                        color = SiteLogTextPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoLibrary,
                                        contentDescription = null,
                                        tint = SiteLogNavy
                                    )
                                },
                                onClick = {
                                    showUploadPopup = false
                                    onQuickUpload(OpsiUnggahCepat.GALERI)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = OpsiUnggahCepat.INSIDENTAL.label,
                                        color = StatusRejectedText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ReportProblem,
                                        contentDescription = null,
                                        tint = StatusRejectedText
                                    )
                                },
                                onClick = {
                                    showUploadPopup = false
                                    onQuickUpload(OpsiUnggahCepat.INSIDENTAL)
                                }
                            )
                        }
                    }

                    rightItems.forEach { item ->
                        NavTabItem(
                            item = item,
                            selected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    item: NavBarItemSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = SiteLogOrange
    val inactiveColor = SiteLogTextSecondary
    val tint = if (selected) activeColor else inactiveColor

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = item.label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
