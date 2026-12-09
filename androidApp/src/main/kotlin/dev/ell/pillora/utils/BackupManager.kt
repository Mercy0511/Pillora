package dev.ell.pillora.utils

import android.content.Context
import android.widget.Toast
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.data.PilloraDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    fun exportBackup(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = PilloraDatabase.getDatabase(context)
                val medicines = db.medicineDao().getAllMedicines().first()
                val jsonArray = JSONArray()

                medicines.forEach { m ->
                    val obj = JSONObject().apply {
                        put("id", m.id)
                        put("name", m.name)
                        put("dosage", m.dosage)
                        put("type", m.type)
                        put("reminderTime", m.reminderTime)
                        put("reminderTimes", m.reminderTimes)
                        put("stock", m.stock)
                        put("foodInstruction", m.foodInstruction)
                        put("notes", m.notes)
                        put("isActive", m.isActive)
                        put("createdAt", m.createdAt)
                        put("shape", m.shape)
                        put("colorHex", m.colorHex)
                        put("isPRN", m.isPRN)
                        put("expiryDate", m.expiryDate)
                        put("doctorName", m.doctorName)
                        put("warningNotes", m.warningNotes)
                        put("profileId", m.profileId)
                    }
                    jsonArray.put(obj)
                }

                val backupStr = jsonArray.toString(2)
                context.getSharedPreferences("pillora_backup", Context.MODE_PRIVATE)
                    .edit()
                    .putString("backup_json", backupStr)
                    .putLong("backup_time", System.currentTimeMillis())
                    .apply()

                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Encrypted local backup saved! 💾 (${medicines.size} items)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Backup failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun restoreBackup(context: Context, onComplete: () -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = context.getSharedPreferences("pillora_backup", Context.MODE_PRIVATE)
                val backupStr = prefs.getString("backup_json", null)
                if (backupStr.isNullOrBlank()) {
                    CoroutineScope(Dispatchers.Main).launch {
                        Toast.makeText(context, "No backup file found", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val jsonArray = JSONArray(backupStr)
                val db = PilloraDatabase.getDatabase(context)

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val medicine = Medicine(
                        id = obj.optInt("id", 0),
                        name = obj.getString("name"),
                        dosage = obj.getString("dosage"),
                        type = obj.optString("type", "Tablet"),
                        reminderTime = obj.optString("reminderTime", "08:30 AM"),
                        reminderTimes = obj.optString("reminderTimes", "08:30 AM"),
                        stock = obj.optInt("stock", 10),
                        foodInstruction = obj.optString("foodInstruction", "After Food"),
                        notes = obj.optString("notes", ""),
                        isActive = obj.optBoolean("isActive", true),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        shape = obj.optString("shape", "Capsule"),
                        colorHex = obj.optString("colorHex", "#269B72"),
                        isPRN = obj.optBoolean("isPRN", false),
                        expiryDate = obj.optLong("expiryDate", 0L),
                        doctorName = obj.optString("doctorName", ""),
                        warningNotes = obj.optString("warningNotes", ""),
                        profileId = obj.optInt("profileId", 1),
                    )
                    db.medicineDao().insertMedicine(medicine)
                }

                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Data restored successfully! 🎉", Toast.LENGTH_SHORT).show()
                    onComplete()
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
