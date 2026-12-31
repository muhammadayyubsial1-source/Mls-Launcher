package com.example.data

import android.content.Context
import com.example.R
import com.example.core.HapticIntensity
import com.example.core.SpringPreset
import com.example.model.FocusMode
import com.example.model.LauncherSettings
import com.example.model.NoteEntry
import com.example.model.ReminderEntry
import com.example.model.WallpaperPreset
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloudAppUsageRecord(
    val appId: String,
    val launchCount: Int,
    val morningCount: Int,
    val afternoonCount: Int,
    val eveningCount: Int,
    val nightCount: Int,
    val lastLaunchMs: Long
)

class LauncherCloudRepository(context: Context) {
    private val appContext = context.applicationContext
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        appContext.getString(R.string.firestore_database_id)
    )

    private val profileDocId = "default_profile"
    private val dateFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    fun currentUserId(): String? = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    private fun requireUserId(): String =
        currentUserId() ?: throw IllegalStateException("Google Sign-In required for cloud sync.")

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    private fun profileRef(uid: String) =
        db.collection("users").document(uid).collection("profile").document(profileDocId)

    private fun notesCollection(uid: String) =
        db.collection("users").document(uid).collection("notes")

    private fun remindersCollection(uid: String) =
        db.collection("users").document(uid).collection("reminders")

    private fun appUsageCollection(uid: String) =
        db.collection("users").document(uid).collection("appUsage")

    suspend fun saveProfile(settings: LauncherSettings): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = profileRef(uid)
        val path = ref.path
        try {
            val existing = ref.get().await()
            val clampedOpacity = settings.glassOpacity.coerceIn(0.08f, 0.70f).toDouble()
            val clampedBlur = settings.blurRadiusDp.coerceIn(0f, 60f).toDouble()
            val clampedShine = settings.specularShine.coerceIn(0f, 1f).toDouble()
            val clampedRoundness = settings.iconRoundness.coerceIn(0.10f, 0.45f).toDouble()
            val clampedStiffness = settings.springStiffness.coerceIn(140f, 1000f).toDouble()
            val clampedDamping = settings.springDamping.coerceIn(0.35f, 1.0f).toDouble()

            if (existing.exists()) {
                val updates = mapOf(
                    "wallpaperId" to settings.wallpaper.id,
                    "darkGlassMode" to settings.darkGlassMode,
                    "glassOpacity" to clampedOpacity,
                    "blurRadiusDp" to clampedBlur,
                    "specularShine" to clampedShine,
                    "iconRoundness" to clampedRoundness,
                    "showBadges" to settings.showBadges,
                    "showLabels" to settings.showLabels,
                    "springPreset" to settings.springPreset.name,
                    "springStiffness" to clampedStiffness,
                    "springDamping" to clampedDamping,
                    "hapticsEnabled" to settings.hapticsEnabled,
                    "hapticIntensity" to settings.hapticIntensity.name,
                    "activeFocus" to settings.activeFocus.name,
                    "showFloatingTabBar" to settings.showFloatingTabBar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "wallpaperId" to settings.wallpaper.id,
                    "darkGlassMode" to settings.darkGlassMode,
                    "glassOpacity" to clampedOpacity,
                    "blurRadiusDp" to clampedBlur,
                    "specularShine" to clampedShine,
                    "iconRoundness" to clampedRoundness,
                    "showBadges" to settings.showBadges,
                    "showLabels" to settings.showLabels,
                    "springPreset" to settings.springPreset.name,
                    "springStiffness" to clampedStiffness,
                    "springDamping" to clampedDamping,
                    "hapticsEnabled" to settings.hapticsEnabled,
                    "hapticIntensity" to settings.hapticIntensity.name,
                    "activeFocus" to settings.activeFocus.name,
                    "showFloatingTabBar" to settings.showFloatingTabBar,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.WRITE, path)
        }
    }

    suspend fun fetchProfile(baseSettings: LauncherSettings): Result<LauncherSettings?> = runCatching {
        val uid = requireUserId()
        val ref = profileRef(uid)
        try {
            val snap = ref.get().await()
            if (!snap.exists()) return@runCatching null
            parseProfile(snap, baseSettings)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.GET, ref.path)
        }
    }

    private fun parseProfile(snap: DocumentSnapshot, base: LauncherSettings): LauncherSettings {
        val wpId = snap.getString("wallpaperId")
        val wallpaper = WallpaperPreset.entries.find { it.id == wpId } ?: base.wallpaper
        val presetName = snap.getString("springPreset")
        val springPreset = SpringPreset.entries.find { it.name == presetName } ?: base.springPreset
        val hapticName = snap.getString("hapticIntensity")
        val hapticIntensity = HapticIntensity.entries.find { it.name == hapticName } ?: base.hapticIntensity
        val focusName = snap.getString("activeFocus")
        val focusMode = FocusMode.entries.find { it.name == focusName } ?: base.activeFocus

        return base.copy(
            wallpaper = wallpaper,
            darkGlassMode = snap.getBoolean("darkGlassMode") ?: base.darkGlassMode,
            glassOpacity = (snap.getDouble("glassOpacity")?.toFloat() ?: base.glassOpacity).coerceIn(0.08f, 0.70f),
            blurRadiusDp = (snap.getDouble("blurRadiusDp")?.toFloat() ?: base.blurRadiusDp).coerceIn(0f, 60f),
            specularShine = (snap.getDouble("specularShine")?.toFloat() ?: base.specularShine).coerceIn(0f, 1f),
            iconRoundness = (snap.getDouble("iconRoundness")?.toFloat() ?: base.iconRoundness).coerceIn(0.10f, 0.45f),
            showBadges = snap.getBoolean("showBadges") ?: base.showBadges,
            showLabels = snap.getBoolean("showLabels") ?: base.showLabels,
            springPreset = springPreset,
            springStiffness = (snap.getDouble("springStiffness")?.toFloat() ?: base.springStiffness).coerceIn(140f, 1000f),
            springDamping = (snap.getDouble("springDamping")?.toFloat() ?: base.springDamping).coerceIn(0.35f, 1.0f),
            hapticsEnabled = snap.getBoolean("hapticsEnabled") ?: base.hapticsEnabled,
            hapticIntensity = hapticIntensity,
            activeFocus = focusMode,
            showFloatingTabBar = snap.getBoolean("showFloatingTabBar") ?: base.showFloatingTabBar
        )
    }

    fun observeNotes(uid: String): Flow<List<NoteEntry>> = callbackFlow {
        val col = notesCollection(uid)
        val listener = col
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorHandler.handle(error, OperationType.LIST, col.path)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val body = doc.getString("body").orEmpty()
                    val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    NoteEntry(
                        id = doc.id,
                        title = title,
                        body = body,
                        timestamp = formatTimestamp(ts)
                    )
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun upsertNote(note: NoteEntry): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeId = sanitizeDocId(note.id)
        val ref = notesCollection(uid).document(safeId)
        val cleanTitle = note.title.trim().take(120).ifBlank { "Untitled Note" }
        val cleanBody = note.body.take(2000)
        try {
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "body" to cleanBody,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "body" to cleanBody,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.WRITE, ref.path)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = notesCollection(uid).document(sanitizeDocId(noteId))
        try {
            ref.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.DELETE, ref.path)
        }
    }

    fun observeReminders(uid: String): Flow<List<ReminderEntry>> = callbackFlow {
        val col = remindersCollection(uid)
        val listener = col
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorHandler.handle(error, OperationType.LIST, col.path)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val completed = doc.getBoolean("completed") ?: false
                    val tag = doc.getString("accentTag") ?: "blue"
                    ReminderEntry(
                        id = doc.id,
                        title = title,
                        isDone = completed,
                        accentTag = tag
                    )
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun upsertReminder(reminder: ReminderEntry): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeId = sanitizeDocId(reminder.id)
        val ref = remindersCollection(uid).document(safeId)
        val cleanTitle = reminder.title.trim().take(200).ifBlank { "Reminder" }
        val cleanTag = if (reminder.accentTag in listOf("blue", "orange", "green", "red")) reminder.accentTag else "blue"
        try {
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "completed" to reminder.isDone,
                        "accentTag" to cleanTag,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "completed" to reminder.isDone,
                        "accentTag" to cleanTag,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.WRITE, ref.path)
        }
    }

    suspend fun upsertAppUsage(record: CloudAppUsageRecord): Result<Unit> = runCatching {
        val uid = requireUserId()
        val safeKey = sanitizeDocId(record.appId.lowercase())
        val ref = appUsageCollection(uid).document(safeKey)
        try {
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "launchCount" to record.launchCount.coerceAtLeast(0),
                        "morningCount" to record.morningCount.coerceAtLeast(0),
                        "afternoonCount" to record.afternoonCount.coerceAtLeast(0),
                        "eveningCount" to record.eveningCount.coerceAtLeast(0),
                        "nightCount" to record.nightCount.coerceAtLeast(0),
                        "lastLaunchMs" to record.lastLaunchMs.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "appId" to record.appId.take(64),
                        "launchCount" to record.launchCount.coerceAtLeast(0),
                        "morningCount" to record.morningCount.coerceAtLeast(0),
                        "afternoonCount" to record.afternoonCount.coerceAtLeast(0),
                        "eveningCount" to record.eveningCount.coerceAtLeast(0),
                        "nightCount" to record.nightCount.coerceAtLeast(0),
                        "lastLaunchMs" to record.lastLaunchMs.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.WRITE, ref.path)
        }
    }

    suspend fun fetchAllAppUsage(): Result<List<CloudAppUsageRecord>> = runCatching {
        val uid = requireUserId()
        val col = appUsageCollection(uid)
        try {
            val snap = col.get().await()
            snap.documents.mapNotNull { doc ->
                val appId = doc.getString("appId") ?: return@mapNotNull null
                CloudAppUsageRecord(
                    appId = appId,
                    launchCount = (doc.getLong("launchCount") ?: 0L).toInt(),
                    morningCount = (doc.getLong("morningCount") ?: 0L).toInt(),
                    afternoonCount = (doc.getLong("afternoonCount") ?: 0L).toInt(),
                    eveningCount = (doc.getLong("eveningCount") ?: 0L).toInt(),
                    nightCount = (doc.getLong("nightCount") ?: 0L).toInt(),
                    lastLaunchMs = doc.getLong("lastLaunchMs") ?: 0L
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FirestoreErrorHandler.handle(e, OperationType.LIST, col.path)
        }
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        val ms = timestamp?.toDate()?.time ?: return "Synced"
        return synchronized(dateFormatter) { dateFormatter.format(Date(ms)) }
    }
}
