package com.argy.sitelog.view

import androidx.annotation.StringRes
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argy.sitelog.R
import com.argy.sitelog.uicontroller.route.DestinasiDokumentasiCrew
import com.argy.sitelog.uicontroller.route.DestinasiLaporan
import com.argy.sitelog.uicontroller.route.DestinasiProfil
import com.argy.sitelog.uicontroller.route.DestinasiProyek
import com.argy.sitelog.uicontroller.route.DestinasiTimCrew
import com.argy.sitelog.uicontroller.route.DestinasiTugasCrew
import com.argy.sitelog.uicontroller.route.DestinasiVerifikasi

enum class OpsiUnggahCepat(@StringRes val labelRes: Int) {
    KAMERA(R.string.opsi_unggah_kamera),
    GALERI(R.string.opsi_unggah_galeri),
    INSIDENTAL(R.string.opsi_unggah_insidental)
}

data class NavBarItemSpec(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun SiteLogTopAppBar(
    title: String = stringResource(R.string.app_name),
    subtitle: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onProfileClick: (() -> Unit)? = null
) {
    val white = colorResource(R.color.white)
    Surface(
        color = colorResource(R.color.sitelog_navy),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.padding_medium) - 2.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = white
                    )
                }
                Spacer(modifier = Modifier.size(dimensionResource(R.dimen.padding_small)))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = white,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = white.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onProfileClick != null) {
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = stringResource(R.string.profil_dan_keluar),
                        tint = white,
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
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val orangeColor = colorResource(R.color.sitelog_orange)
    val navyColor = colorResource(R.color.sitelog_navy)
    val primaryText = colorResource(R.color.sitelog_text_primary)
    val dangerColor = colorResource(R.color.status_rejected_text)
    val white = colorResource(R.color.white)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = surfaceColor,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = colorResource(R.color.sitelog_border), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_extra_small),
                        vertical = dimensionResource(R.dimen.padding_small)
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (role.equals("SUPERVISOR", ignoreCase = true)) {
                    val items = listOf(
                        NavBarItemSpec(DestinasiProyek.route, R.string.nav_proyek, Icons.Filled.Folder),
                        NavBarItemSpec(DestinasiTimCrew.route, R.string.nav_tim_crew, Icons.Filled.Groups),
                        NavBarItemSpec(DestinasiVerifikasi.route, R.string.nav_verifikasi, Icons.Filled.CheckCircle),
                        NavBarItemSpec(DestinasiLaporan.route, R.string.nav_laporan, Icons.Filled.Description)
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
                        NavBarItemSpec(DestinasiProyek.route, R.string.nav_proyek_saya, Icons.Filled.Folder),
                        NavBarItemSpec(DestinasiTugasCrew.route, R.string.nav_tugas, Icons.Filled.TaskAlt)
                    )
                    val rightItems = listOf(
                        NavBarItemSpec(DestinasiDokumentasiCrew.route, R.string.nav_dokumentasi, Icons.Filled.PhotoLibrary),
                        NavBarItemSpec(DestinasiProfil.route, R.string.nav_profil, Icons.Filled.Person)
                    )

                    leftItems.forEach { item ->
                        NavTabItem(
                            item = item,
                            selected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Tombol tengah highlight oranye khusus Crew: tap = buka Unggah, tahan lama = pop-up 3 opsi
                    Box(
                        modifier = Modifier.weight(1.1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_medium)))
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
                                    .size(dimensionResource(R.dimen.upload_fab_size))
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(orangeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = stringResource(R.string.desc_unggah_bukti),
                                    tint = white,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_nav))
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.nav_unggah),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = orangeColor,
                                maxLines = 1
                            )
                        }

                        DropdownMenu(
                            expanded = showUploadPopup,
                            onDismissRequest = { showUploadPopup = false },
                            modifier = Modifier.background(surfaceColor)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(OpsiUnggahCepat.KAMERA.labelRes),
                                        color = primaryText,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = navyColor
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
                                        text = stringResource(OpsiUnggahCepat.GALERI.labelRes),
                                        color = primaryText,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoLibrary,
                                        contentDescription = null,
                                        tint = navyColor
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
                                        text = stringResource(OpsiUnggahCepat.INSIDENTAL.labelRes),
                                        color = dangerColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ReportProblem,
                                        contentDescription = null,
                                        tint = dangerColor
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
    val label = stringResource(item.labelRes)
    val tint = if (selected) {
        colorResource(R.color.sitelog_orange)
    } else {
        colorResource(R.color.sitelog_text_secondary)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_medium)))
            .clickable(onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.padding_extra_small), horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_nav))
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
