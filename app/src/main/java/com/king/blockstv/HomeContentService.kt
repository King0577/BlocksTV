package com.king.blockstv

import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import org.json.JSONArray
import org.json.JSONObject

internal enum class HomeAction(val id: String) {
    RESUME("resume"), EASY("start-1"), EXPERT("start-10");

    companion object {
        const val EXTRA = "com.gentv.tv.home.ACTION_ID"

        fun fromIntent(intent: Intent): HomeAction? {
            if (intent.action != Intent.ACTION_VIEW) return null
            val id = intent.getStringExtra(EXTRA)
            return entries.firstOrNull { it.id == id }
        }
    }
}

class HomeContentService : Service() {
    private lateinit var worker: HandlerThread
    private lateinit var endpoint: Messenger

    override fun onCreate() {
        super.onCreate()
        worker = HandlerThread("BlocksTV home content").apply { start() }
        endpoint = Messenger(Handler(worker.looper) { request ->
            respond(request)
            true
        })
    }

    override fun onBind(intent: Intent): IBinder? =
        if (intent.action == BIND_ACTION) endpoint.binder else null

    override fun onDestroy() {
        worker.quit()
        super.onDestroy()
    }

    private fun respond(request: Message) {
        if (request.what != REQUEST || request.sendingUid < 0) return
        val packages = packageManager.getPackagesForUid(request.sendingUid) ?: return
        if (HOST_PACKAGE !in packages) return
        val reply = request.replyTo ?: return
        val component = ComponentName(this, MainActivity::class.java)
        val data = request.data
        if (data.getInt("protocolMajor") != PROTOCOL_MAJOR ||
            data.getString("component") != component.flattenToShortString()
        ) return

        val snapshot = buildSnapshot(component, data.getBoolean("mediaGrid"))
        val response = Message.obtain(null, SNAPSHOT).apply {
            arg1 = request.arg1
            this.data = Bundle().apply { putString("snapshot", snapshot.toString()) }
        }
        try {
            reply.send(response)
        } catch (_: RemoteException) {
            // The host can unbind while the response is being prepared.
        }
    }

    private fun buildSnapshot(component: ComponentName, grid: Boolean): JSONObject {
        val localized = withGameLocale()
        fun card(action: HomeAction, title: Int, subtitle: Int, image: Int) = JSONObject()
            .put("id", action.id)
            .put("title", localized.getString(title))
            .put("subtitle", localized.getString(subtitle))
            .put("image", "android.resource://$packageName/$image")
            .put("activity", component.flattenToShortString())
            .put("actionId", action.id)

        val items = JSONArray()
            .put(card(HomeAction.RESUME, R.string.home_resume, R.string.home_resume_hint, R.drawable.gentv_resume))
            .put(card(HomeAction.EASY, R.string.home_easy, R.string.home_easy_hint, R.drawable.gentv_easy))
            .put(card(HomeAction.EXPERT, R.string.home_expert, R.string.home_expert_hint, R.drawable.gentv_expert))

        return JSONObject()
            .put("protocolMajor", PROTOCOL_MAJOR)
            .put("snapshotId", "blockstv-${if (grid) "grid" else "row"}")
            .put("template", if (grid) "media_grid" else "media_row")
            .put("title", localized.getString(R.string.home_title))
            .put("privacy", "public")
            .put("ttlSeconds", 300)
            .put("items", items)
    }

    private companion object {
        const val HOST_PACKAGE = "com.gentv.tv"
        const val BIND_ACTION = "com.gentv.tv.home.BIND_CONTENT"
        const val PROTOCOL_MAJOR = 1
        const val REQUEST = 1
        const val SNAPSHOT = 2
    }
}
