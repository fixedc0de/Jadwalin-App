package com.oxygen.jadwalin.util

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.oxygen.jadwalin.data.local.AppDatabase
import com.oxygen.jadwalin.data.local.AppPreferences
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Locale

class RescheduleAlarmsWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("ALARM_DEBUG", "RescheduleAlarmsWorker: Memulai penjadwalan ulang...")
        
        return try {
            val db = AppDatabase.getDatabase(context).jadwalDao()
            val allJadwal = db.getAllJadwal().first()

            allJadwal.forEach { jadwal ->
                if (jadwal.is_active) {
                    AlarmScheduler.scheduleAlarm(
                        ctx = context,
                        id = jadwal.id,
                        judul = jadwal.judul,
                        iso = jadwal.waktu_mulai,
                        menitSebelum = jadwal.menitSebelumnya,
                        isRecurring = jadwal.isRecurring
                    )
                }
            }

            // Reschedule Alarm Snooze jika HP reboot saat Snooze berjalan
            val appPrefs = AppPreferences(context)
            val snoozeId = appPrefs.activeSnoozeIdFlow.first()
            val snoozeJudul = appPrefs.activeSnoozeJudulFlow.first()
            val snoozeIso = appPrefs.activeSnoozeIsoFlow.first()

            if (snoozeId != -1 && !snoozeJudul.isNullOrEmpty() && !snoozeIso.isNullOrEmpty()) {
                val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                val snoozeDate = parser.parse(snoozeIso)
                if (snoozeDate != null && snoozeDate.time > System.currentTimeMillis()) {
                    AlarmScheduler.scheduleAlarm(
                        ctx = context,
                        id = snoozeId,
                        judul = snoozeJudul,
                        iso = snoozeIso,
                        menitSebelum = 0,
                        isRecurring = false
                    )
                    Log.d("ALARM_DEBUG", "RescheduleAlarmsWorker: Berhasil mereschedule alarm Snooze aktif ($snoozeJudul)")
                } else {
                    appPrefs.clearActiveSnooze()
                }
            }
            
            Log.d("ALARM_DEBUG", "RescheduleAlarmsWorker: Berhasil menjadwalkan ulang ${allJadwal.size} alarm.")
            Result.success()
        } catch (e: Exception) {
            Log.e("ALARM_DEBUG", "RescheduleAlarmsWorker: Gagal!", e)
            Result.retry()
        }
    }
}
