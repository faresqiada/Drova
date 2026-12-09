package com.example.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.designsystem.AppLanguage
import com.example.core.designsystem.DrovaLanguageManager

/**
 * One DROVA step, one sound.
 *
 * Android fixes a notification channel's sound the moment the channel is created, so every step
 * owns a channel of its own. Sharing one channel would make the whole app ring the same way.
 *
 * The same clip also plays through [SoundPool] while the app is on screen: a channel sound only
 * rings when a notification is posted to the shade, and the captain watching the trip screen
 * should still hear that the order was accepted or that a message arrived.
 */
enum class DrovaEvent(
    val channelId: String,
    val channelTitleAr: String,
    val channelTitleEn: String,
    val soundRes: Int
) {
    ORDER_ACCEPTED(
        "drova_step_order_accepted",
        "قبول الطلب",
        "Order accepted",
        R.raw.snd_order_accepted
    ),
    PICKED_UP(
        "drova_step_picked_up",
        "استلام الطلب من المطعم",
        "Order picked up",
        R.raw.snd_picked_up
    ),
    ON_THE_WAY(
        "drova_step_on_the_way",
        "في الطريق للعميل",
        "On the way to the customer",
        R.raw.snd_on_the_way
    ),
    DELIVERED(
        "drova_step_delivered",
        "تم التوصيل",
        "Order delivered",
        R.raw.snd_delivered
    ),
    MESSAGE(
        "drova_step_message",
        "رسالة أو فويس",
        "Message or voice note",
        R.raw.snd_message
    ),
    ON_THE_WAY_OFFER(
        "drova_step_on_the_way_offer",
        "طلب في سكتك",
        "Order on your way",
        R.raw.snd_on_the_way_offer
    ),
    NEW_ORDER(
        "drova_step_new_order",
        "طلب جديد للمطعم",
        "New order for the restaurant",
        R.raw.snd_new_order
    ),
    EARNINGS(
        "drova_step_earnings",
        "الأرباح والسحب",
        "Earnings and payouts",
        R.raw.snd_earnings
    );

    fun title(): String = if (DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC) {
        channelTitleAr
    } else {
        channelTitleEn
    }
}

object DrovaNotifier {

    private const val CHANNEL_GROUP_ID = "drova_steps"
    private const val EXTRA_EVENT_CHANNEL = "drova_event_channel"
    private const val FIRST_NOTIFICATION_ID = 4100

    private var appContext: Context? = null
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<Int, Int>()
    private var nextNotificationId = FIRST_NOTIFICATION_ID

    @Volatile
    private var foreground = false

    /** Called once from the app start: builds the step channels and preloads their clips. */
    fun install(context: Context) {
        val app = context.applicationContext
        if (appContext === app) return
        appContext = app
        createChannels(app)
        warmSounds(app)
    }

    /** MainActivity keeps this in step with onResume/onPause so a step never rings twice. */
    fun setForeground(value: Boolean) {
        foreground = value
    }

    /**
     * Announces one step. On screen the clip plays straight away; in the background the system
     * notification carries the same sound plus the words the person needs to read.
     */
    fun notifyEvent(
        event: DrovaEvent,
        titleAr: String,
        bodyAr: String,
        titleEn: String = titleAr,
        bodyEn: String = bodyAr,
        dedupeKey: String? = null
    ) {
        val context = appContext ?: return
        if (foreground) {
            play(event)
            return
        }
        if (!canPost(context)) {
            // Notifications are off: the clip is all this step can still give the person.
            play(event)
            return
        }
        val isArabic = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
        val title = if (isArabic) titleAr else titleEn
        val body = if (isArabic) bodyAr else bodyEn
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_EVENT_CHANNEL, event.channelId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            event.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, event.channelId)
            .setSmallIcon(R.drawable.ic_stat_drova)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setSound(soundUri(context, event))
            .build()
        val id = dedupeKey?.hashCode() ?: nextNotificationId++
        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }

    /** Plays a step's clip in the app itself. Silent if the pool has not finished loading. */
    fun play(event: DrovaEvent) {
        val pool = soundPool ?: return
        val loaded = soundIds[event.soundRes] ?: return
        if (loaded == 0) return
        runCatching { pool.play(loaded, 1f, 1f, 1, 0, 1f) }
    }

    private fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.createNotificationChannelGroup(
            NotificationChannelGroup(CHANNEL_GROUP_ID, "DROVA")
        )
        DrovaEvent.values().forEach { event ->
            val channel = NotificationChannel(
                event.channelId,
                event.title(),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                group = CHANNEL_GROUP_ID
                description = if (DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC) {
                    "صوت مميز لكل خطوة: ${event.channelTitleAr}"
                } else {
                    "Its own sound for every step: ${event.channelTitleEn}"
                }
                enableVibration(true)
                enableLights(true)
                setSound(soundUri(context, event), notificationAudioAttributes())
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun warmSounds(context: Context) {
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(notificationAudioAttributes())
            .build()
        soundPool = pool
        DrovaEvent.values().forEach { event ->
            soundIds[event.soundRes] = runCatching { pool.load(context, event.soundRes, 1) }.getOrDefault(0)
        }
    }

    private fun soundUri(context: Context, event: DrovaEvent): Uri =
        Uri.parse("android.resource://${context.packageName}/${event.soundRes}")

    private fun notificationAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

    private fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
