package com.argy.sitelog.view

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

enum class OpsiUnggahCepat(@param:StringRes val labelRes: Int) {
    KAMERA(R.string.opsi_unggah_kamera),
    GALERI(R.string.opsi_unggah_galeri),
    INSIDENTAL(R.string.opsi_unggah_insidental)
}

data class NavBarItemSpec(
    val route: String,
    @param:StringRes val labelRes: Int,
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
    val bgColor = colorResource(R.color.sitelog_background)
    val surfaceSoft = colorResource(R.color.sitelog_surface_soft)
    val navy = colorResource(R.color.sitelog_navy)
    val textPrimary = colorResource(R.color.sitelog_text_primary)
    val textSecondary = colorResource(R.color.sitelog_text_secondary)

    Surface(
        color = bgColor,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_large),
                    vertical = dimensionResource(R.dimen.padding_small) + 4.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                Surface(
                    shape = CircleShape,
                    color = surfaceSoft,
                    modifier = Modifier.size(40.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = navy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.size(dimensionResource(R.dimen.padding_small) + 4.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = textPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onProfileClick != null) {
                Surface(
                    shape = CircleShape,
                    color = surfaceSoft,
                    modifier = Modifier.size(42.dp)
                ) {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = stringResource(R.string.profil_dan_keluar),
                            tint = navy,
                            modifier = Modifier.size(22.dp)
                        )
                    }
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
    isUploadDialExpanded: Boolean = false,
    onUploadDialExpandedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val surfaceColor = colorResource(R.color.sitelog_surface)
    val borderColor = colorResource(R.color.sitelog_border)
    val bgColor = colorResource(R.color.sitelog_background)
    val orangeColor = colorResource(R.color.sitelog_orange)
    val closeColor = colorResource(R.color.dial_close_bg)
    val white = colorResource(R.color.white)
    val pillRadius = dimensionResource(R.dimen.radius_pill)
    val orbSize = dimensionResource(R.dimen.upload_fab_size)
    val isSupervisor = role.equals("SUPERVISOR", ignoreCase = true)

    val orbBgColor by animateColorAsState(
        targetValue = if (isUploadDialExpanded) closeColor else orangeColor,
        animationSpec = tween(durationMillis = 200),
        label = "centerOrbBg"
    )
    val orbRotation by animateFloatAsState(
        targetValue = if (isUploadDialExpanded) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "centerOrbRotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = 10.dp
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (isSupervisor) {
            val items = listOf(
                NavBarItemSpec(DestinasiProyek.route, R.string.nav_proyek, Icons.Filled.Folder),
                NavBarItemSpec(DestinasiTimCrew.route, R.string.nav_tim_crew, Icons.Filled.Groups),
                NavBarItemSpec(DestinasiVerifikasi.route, R.string.nav_verifikasi, Icons.Filled.CheckCircle),
                NavBarItemSpec(DestinasiLaporan.route, R.string.nav_laporan, Icons.Filled.Description)
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                shape = RoundedCornerShape(pillRadius),
                color = surfaceColor,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items.forEach { item ->
                        NavTabItem(
                            item = item,
                            selected = currentRoute == item.route,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp),
                    shape = RoundedCornerShape(pillRadius),
                    color = surfaceColor,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        leftItems.forEach { item ->
                            NavTabItem(
                                item = item,
                                selected = currentRoute == item.route,
                                onClick = {
                                    onUploadDialExpandedChange(false)
                                    onNavigate(item.route)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Slot tengah untuk label tombol Unggah yang menonjol di atas
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                                .padding(bottom = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.nav_unggah),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = orangeColor,
                                maxLines = 1
                            )
                        }

                        rightItems.forEach { item ->
                            NavTabItem(
                                item = item,
                                selected = currentRoute == item.route,
                                onClick = {
                                    onUploadDialExpandedChange(false)
                                    onNavigate(item.route)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Tombol tengah melayang khusus Crew (Opsi 2: tap = unggah default, tahan lama = menu radial 3 opsi)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                        .size(orbSize + 6.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(orbSize)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(orbBgColor)
                            .combinedClickable(
                                onClick = {
                                    if (isUploadDialExpanded) {
                                        onUploadDialExpandedChange(false)
                                    } else {
                                        onQuickUpload(null)
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUploadDialExpandedChange(true)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isUploadDialExpanded) Icons.Filled.Close else Icons.Filled.CameraAlt,
                            contentDescription = stringResource(
                                if (isUploadDialExpanded) R.string.desc_tutup_menu_unggah else R.string.desc_unggah_bukti
                            ),
                            tint = white,
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer { rotationZ = orbRotation }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RadialUploadMenuOverlay(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectOption: (OpsiUnggahCepat) -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "radialDialProgress"
    )

    if (!expanded && progress <= 0.01f) return

    BackHandler(enabled = expanded) {
        onDismiss()
    }

    val clampedAlpha = progress.coerceIn(0f, 1f)
    val scrimColor = colorResource(R.color.dial_scrim)
    val galeriBg = colorResource(R.color.dial_galeri_bg)
    val kameraBg = colorResource(R.color.dial_kamera_bg)
    val insidentalBg = colorResource(R.color.dial_insidental_bg)
    val closeBg = colorResource(R.color.dial_close_bg)
    val white = colorResource(R.color.white)
    val orbSize = dimensionResource(R.dimen.upload_fab_size)
    val bubbleSize = dimensionResource(R.dimen.dial_bubble_size)
    val closeRotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "radialCloseRotation"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim redup halus di belakang menu radial
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = 0.62f * clampedAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )

        // Jangkar menu radial tepat sejajar dengan tombol tengah mengambang
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Gelembung kiri: Galeri
            RadialDialBubble(
                label = stringResource(R.string.label_dial_galeri),
                icon = Icons.Filled.PhotoLibrary,
                containerColor = galeriBg,
                bubbleSize = bubbleSize,
                offsetX = (-96f * progress).dp,
                offsetY = (-76f * progress).dp,
                progress = progress,
                clampedAlpha = clampedAlpha,
                onClick = {
                    onDismiss()
                    onSelectOption(OpsiUnggahCepat.GALERI)
                }
            )

            // Gelembung tengah atas: Kamera Belakang
            RadialDialBubble(
                label = stringResource(R.string.label_dial_kamera),
                icon = Icons.Filled.CameraAlt,
                containerColor = kameraBg,
                bubbleSize = bubbleSize,
                offsetX = 0.dp,
                offsetY = (-132f * progress).dp,
                progress = progress,
                clampedAlpha = clampedAlpha,
                onClick = {
                    onDismiss()
                    onSelectOption(OpsiUnggahCepat.KAMERA)
                }
            )

            // Gelembung kanan: Laporan Insidental
            RadialDialBubble(
                label = stringResource(R.string.label_dial_insidental),
                icon = Icons.Filled.ReportProblem,
                containerColor = insidentalBg,
                bubbleSize = bubbleSize,
                offsetX = (96f * progress).dp,
                offsetY = (-76f * progress).dp,
                progress = progress,
                clampedAlpha = clampedAlpha,
                onClick = {
                    onDismiss()
                    onSelectOption(OpsiUnggahCepat.INSIDENTAL)
                }
            )

            // Tombol tutup (X) tepat di atas tombol tengah agar tetap terang di atas scrim
            Box(
                modifier = Modifier
                    .size(orbSize + 6.dp)
                    .graphicsLayer { alpha = clampedAlpha }
                    .clip(CircleShape)
                    .background(closeBg.copy(alpha = 0.25f))
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(orbSize)
                        .shadow(10.dp, CircleShape)
                        .clip(CircleShape)
                        .background(closeBg)
                        .border(1.5.dp, white.copy(alpha = 0.22f), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.desc_tutup_menu_unggah),
                        tint = white,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer { rotationZ = closeRotation }
                    )
                }
            }
        }
    }
}

@Composable
private fun RadialDialBubble(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    bubbleSize: Dp,
    offsetX: Dp,
    offsetY: Dp,
    progress: Float,
    clampedAlpha: Float,
    onClick: () -> Unit
) {
    val white = colorResource(R.color.white)
    val closeBg = colorResource(R.color.dial_close_bg)
    val scale = (0.35f + 0.65f * progress).coerceAtLeast(0.1f)

    Column(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = clampedAlpha
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(bubbleSize + 12.dp)
                .clip(CircleShape)
                .background(containerColor.copy(alpha = 0.26f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(bubbleSize)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(containerColor)
                    .border(1.5.dp, white.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = white,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = closeBg.copy(alpha = 0.86f)
        ) {
            Text(
                text = label,
                color = white,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                maxLines = 1
            )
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
    val activeBg = colorResource(R.color.sitelog_orange_soft)
    val activeTint = colorResource(R.color.sitelog_orange)
    val inactiveTint = colorResource(R.color.sitelog_text_secondary)

    val containerColor by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "navTabBg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) activeTint else inactiveTint,
        animationSpec = tween(durationMillis = 180),
        label = "navTabTint"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_nav))
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 9.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
