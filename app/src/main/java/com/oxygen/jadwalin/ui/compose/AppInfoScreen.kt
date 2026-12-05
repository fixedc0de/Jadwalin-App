package com.oxygen.jadwalin.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppInfoScreen(
    onBackClick: () -> Unit = {}
) {
    val colors = JadwalinTheme.colors

    Scaffold(
        containerColor = colors.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                AppInfoTopNav(onBackClick)
            }

            item { AppInfoHeader() }

            item { AppMissionCard() }

            item { AppSectionTitle("FITUR UNGGULAN", "Versi 1.0.0") }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppFeatureRow(
                        icon = Icons.Rounded.AlarmOn,
                        iconBg = colors.primary.copy(alpha = 0.15f),
                        iconTint = colors.primary,
                        title = "Alarm Presisi Maksimal",
                        subtitle = "Menggunakan AlarmClock & Service agar pengingat berbunyi tepat waktu meski HP dalam mode hemat daya."
                    )
                    AppFeatureRow(
                        icon = Icons.Rounded.CloudSync,
                        iconBg = colors.success.copy(alpha = 0.15f),
                        iconTint = colors.success,
                        title = "Sinkronisasi Cloud Real-time",
                        subtitle = "Data jadwal otomatis tersimpan di cloud, aman dari kehilangan data saat ganti perangkat."
                    )
                    AppFeatureRow(
                        icon = Icons.Rounded.Category,
                        iconBg = colors.catKerja.copy(alpha = 0.15f),
                        iconTint = colors.catKerja,
                        title = "Kategori Kustom & Warna",
                        subtitle = "Pengelompokan agenda fleksibel dengan pilihan warna kustom dan filter dinamis."
                    )
                    AppFeatureRow(
                        icon = Icons.Rounded.MarkEmailRead,
                        iconBg = colors.catKuliah.copy(alpha = 0.15f),
                        iconTint = colors.catKuliah,
                        title = "Verifikasi Email OTP",
                        subtitle = "Sistem keamanan pendaftaran akun terverifikasi dengan pengiriman kode OTP email instan."
                    )
                }
            }

            item { AppSectionTitle("RIWAYAT VERSI", "Changelog") }

            item {
                VersionCard(
                    version = "Versi 1.0.0 (Terbaru)",
                    date = "Desember 2026",
                    description = "• Peluncuran perdana Jadwalin App.\n• Antarmuka intuitif berbasis Jetpack Compose.\n• Sistem alarm presisi, verifikasi OTP email, dan sinkronisasi cloud Vercel."
                )
            }

            item { AppFooter() }

            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}

@Composable
fun AppInfoTopNav(onBackClick: () -> Unit) {
    val colors = JadwalinTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onBackClick() }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null, tint = colors.primary, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Pengaturan", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Surface(color = colors.primary.copy(alpha = 0.1f), shape = CircleShape) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(colors.primary))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tentang Jadwalin", color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AppInfoHeader() {
    Column {
        Text("Tentang Jadwalin", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = JadwalinTheme.colors.textPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Partner manajemen waktu cerdas Anda yang dirancang untuk memastikan setiap detik berharga Anda tidak terbuang sia-sia.", style = MaterialTheme.typography.bodyMedium, color = JadwalinTheme.colors.textSecondary, lineHeight = 22.sp)
    }
}

@Composable
fun AppMissionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = JadwalinShapes.Card,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(JadwalinTheme.gradient).padding(24.dp)) {
            Surface(color = Color.White.copy(alpha = 0.15f), shape = CircleShape) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("MISI APLIKASI", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Membangun pengalaman manajemen jadwal yang sederhana, presisi, dan indah tanpa mengganggu fokus aktivitas harian Anda.",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp
            )
        }
    }
}

@Composable
fun AppSectionTitle(title: String, badge: String) {
    val colors = JadwalinTheme.colors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = colors.textHint, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(badge, color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AppFeatureRow(icon: ImageVector, iconBg: Color, iconTint: Color, title: String, subtitle: String) {
    val colors = JadwalinTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        shape = JadwalinShapes.Card,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSystemInDarkTheme()) 0.dp else 2.dp),
        border = if (isSystemInDarkTheme()) androidx.compose.foundation.BorderStroke(1.dp, colors.divider) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
fun VersionCard(version: String, date: String, description: String) {
    val colors = JadwalinTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
        shape = JadwalinShapes.Card,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSystemInDarkTheme()) 0.dp else 2.dp),
        border = if (isSystemInDarkTheme()) androidx.compose.foundation.BorderStroke(1.dp, colors.divider) else null
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = version,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = colors.success.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = date,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.success,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, lineHeight = 22.sp)
        }
    }
}

@Composable
fun AppFooter() {
    val colors = JadwalinTheme.colors
    Column(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("© 2026 Jadwalin Mobile App • All Rights Reserved", fontSize = 12.sp, color = colors.textHint, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
    }
}
