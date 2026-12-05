package com.oxygen.jadwalin

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.oxygen.jadwalin.data.local.AppDatabase
import com.oxygen.jadwalin.data.local.AppPreferences
import com.oxygen.jadwalin.data.local.CategoryPreferences
import com.oxygen.jadwalin.data.local.JadwalEntity
import com.oxygen.jadwalin.data.local.ThemePreferences
import com.oxygen.jadwalin.data.remote.JadwalApi
import com.oxygen.jadwalin.data.remote.NetworkClient
import com.oxygen.jadwalin.data.repository.JadwalRepository
import com.oxygen.jadwalin.databinding.ActivityMainBinding
import com.oxygen.jadwalin.ui.compose.AddEditJadwalSheet
import com.oxygen.jadwalin.ui.compose.JadwalinTheme
import com.oxygen.jadwalin.ui.viewmodel.JadwalViewModel
import com.oxygen.jadwalin.ui.viewmodel.JadwalViewModelFactory
import com.oxygen.jadwalin.ui.viewmodel.ThemeViewModel
import com.oxygen.jadwalin.ui.viewmodel.ThemeViewModelFactory
import com.oxygen.jadwalin.util.AlarmScheduler
import com.oxygen.jadwalin.util.RescheduleAlarmsWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var vm: JadwalViewModel
    private lateinit var tp: ThemePreferences
    private lateinit var appPrefs: AppPreferences
    private lateinit var catPrefs: CategoryPreferences
    private var activePermissionDialog: AlertDialog? = null

    private val showSheetState = mutableStateOf(false)
    private val editingJadwalState = mutableStateOf<JadwalEntity?>(null)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        checkPermissionsSequentially()
    }

    override fun onCreate(s: Bundle?) {
        // 1. Setup Preferensi & Tema (Dark/Light Mode)
        appPrefs = AppPreferences(this)
        tp = ThemePreferences(this)
        catPrefs = CategoryPreferences(this)

        val mode = runBlocking { tp.themeModeFlow.first() }
        val initialNightMode = when(mode) {
            ThemePreferences.MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            ThemePreferences.MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(initialNightMode)

        var lastAppliedNightMode = initialNightMode
        val themeVm = ViewModelProvider(this, ThemeViewModelFactory(tp))[ThemeViewModel::class.java]
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                themeVm.themeMode.collect { currentMode ->
                    val nightMode = when(currentMode) {
                        ThemePreferences.MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                        ThemePreferences.MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    }
                    if (nightMode != lastAppliedNightMode) {
                        lastAppliedNightMode = nightMode
                        AppCompatDelegate.setDefaultNightMode(nightMode)
                    }
                }
            }
        }

        super.onCreate(s)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Setup window insets and appearance
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Tangani insets untuk Floating Dock
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(b.dockContainer) { view, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            val params = view.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.bottomMargin = systemBars.bottom + (24 * resources.displayMetrics.density).toInt()
            view.layoutParams = params
            insets
        }

        // 2. Setup ViewModel
        val d = AppDatabase.getDatabase(this).jadwalDao()
        val api = NetworkClient.getRetrofit(this).create(JadwalApi::class.java)
        val r = JadwalRepository(d, api)
        vm = ViewModelProvider(this, JadwalViewModelFactory(r, catPrefs))[JadwalViewModel::class.java]

        // Sinkronisasi dan penjadwalan ulang alarm
        androidx.work.WorkManager.getInstance(this).enqueue(
            androidx.work.OneTimeWorkRequestBuilder<RescheduleAlarmsWorker>().build()
        )

        val defaultReminderMinutes = runBlocking {
            try { appPrefs.reminderMinutesFlow.first() } catch (_: Exception) { 30 }
        }

        // Setup Compose Sheet Container
        b.composeSheetContainer.setContent {
            val showSheet by showSheetState
            val editingJadwal by editingJadwalState
            val categories by vm.categories.collectAsState()

            JadwalinTheme {
                if (showSheet) {
                    AddEditJadwalSheet(
                        jadwalToEdit = editingJadwal,
                        categories = categories,
                        defaultReminderMinutes = defaultReminderMinutes,
                        onDismiss = { showSheetState.value = false },
                        onSave = { entity ->
                            if (editingJadwal == null) {
                                vm.simpanJadwal(entity)
                            } else {
                                vm.updateJadwal(entity)
                            }

                            AlarmScheduler.scheduleAlarm(
                                ctx = this@MainActivity,
                                id = entity.id,
                                judul = entity.judul,
                                iso = entity.waktu_mulai,
                                menitSebelum = entity.menitSebelumnya,
                                isRecurring = entity.isRecurring
                            )

                            Toast.makeText(
                                this@MainActivity,
                                if (editingJadwal == null) "Jadwal berhasil disimpan!" else "Jadwal berhasil diperbarui!",
                                Toast.LENGTH_SHORT
                            ).show()

                            showSheetState.value = false
                        },
                        onAddCategory = { name, colorHex ->
                            vm.addCategory(name, colorHex)
                        }
                    )
                }
            }
        }

        // 3. Setup Navigation
        val nhf = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val nc = nhf.navController
        b.bottomNav.setupWithNavController(nc)

        // Sembunyikan BottomNav di Login/Register
        nc.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.loginFragment || destination.id == R.id.registerFragment) {
                b.dockContainer.visibility = View.GONE
                b.fabTambah.visibility = View.GONE
            } else {
                b.dockContainer.visibility = View.VISIBLE
                b.fabTambah.visibility = View.VISIBLE
            }
        }

        // Cek Login secara otomatis
        lifecycleScope.launch {
            val token = appPrefs.tokenFlow.first()
            if (token == null) {
                nc.navigate(R.id.loginFragment)
            }
        }

        // Reset ke menu settings utama saat tab settings diklik lagi
        b.bottomNav.setOnItemReselectedListener { item ->
            if (item.itemId == R.id.settingsFragment) {
                nc.popBackStack(R.id.settingsFragment, false)
            }
        }

        b.bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.settingsFragment) {
                nc.popBackStack(R.id.settingsFragment, false)
                nc.navigate(R.id.settingsFragment)
            } else {
                nc.navigate(item.itemId)
            }
            true
        }

        // 4. Setup FAB
        b.fabTambah.setOnClickListener { showAddDialog() }

        // 5. Cek & Request Permission secara berurutan
        if (s == null) {
            checkPermissionsSequentially()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        activePermissionDialog?.dismiss()
        activePermissionDialog = null
    }

    private fun checkPermissionsSequentially() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED -> {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED -> {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
            }

            else -> {
                if (!checkBatteryOptimization()) {
                    checkExactAlarmPermission()
                }
            }
        }
    }

    private fun checkBatteryOptimization(): Boolean {
        val powerManager = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                activePermissionDialog?.dismiss()
                activePermissionDialog = AlertDialog.Builder(this)
                    .setTitle("Optimasi Baterai Aktif")
                    .setMessage("Agar alarm selalu berbunyi tepat waktu, mohon nonaktifkan optimasi baterai untuk aplikasi ini.")
                    .setCancelable(false)
                    .setPositiveButton("Buka Pengaturan") { _, _ ->
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:$packageName")
                        }
                        try {
                            startActivity(intent)
                        } catch (e: Exception) {
                            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        }
                    }
                    .setNegativeButton("Nanti") { _, _ ->
                        checkExactAlarmPermission()
                    }
                    .show()
                return true
            }
        }
        return false
    }

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            try {
                if (!alarmManager.canScheduleExactAlarms()) {
                    activePermissionDialog?.dismiss()
                    activePermissionDialog = AlertDialog.Builder(this)
                        .setTitle("Izin Alarm Presisi")
                        .setMessage("Jadwalin membutuhkan izin 'Alarm Tepat Waktu' agar pengingat jadwal Anda berbunyi tepat pada waktunya.\n\nTanpa izin ini, sistem mungkin menunda alarm untuk menghemat baterai.")
                        .setCancelable(false)
                        .setPositiveButton("Buka Pengaturan") { _, _ ->
                            try {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.fromParts("package", packageName, null)
                                }
                                startActivity(intent)
                            } catch (e: Exception) {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", packageName, null)
                                }
                                startActivity(intent)
                            }
                        }
                        .setNegativeButton("Nanti") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .show()
                }
            } catch (e: Exception) {
                android.util.Log.e("ALARM_DEBUG", "Gagal mengecek izin alarm: ${e.message}")
            }
        }
    }

    fun showAddDialog() {
        editingJadwalState.value = null
        showSheetState.value = true
    }

    fun showEditDialog(jadwal: JadwalEntity) {
        editingJadwalState.value = jadwal
        showSheetState.value = true
    }
}
