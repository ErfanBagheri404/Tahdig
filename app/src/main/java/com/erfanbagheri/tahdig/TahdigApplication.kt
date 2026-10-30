package com.erfanbagheri.tahdig

import android.app.Application
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.data.prefs.TimerStore
import com.erfanbagheri.tahdig.util.IngredientRegistry
import com.erfanbagheri.tahdig.util.NutritionDB
import com.erfanbagheri.tahdig.util.SubstitutionRegistry
import com.erfanbagheri.tahdig.util.TechniqueRegistry
import com.erfanbagheri.tahdig.util.OccasionRegistry

class TahdigApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsStore.init(this)
        TimerStore.init(this)
        // Alarms do not survive force-stop on some OEMs — re-arm on launch (#95).
        TimerStore.rearmAll(this)
        // Seed registries parse ~450ms of JSON on this device — off the main thread.
        // Every registry read latches on first use, so callers never see a half-loaded table.
        val appContext = applicationContext
        Thread {
            val a = appContext.assets
            NutritionDB.load(a)
            IngredientRegistry.load(appContext)
            SubstitutionRegistry.load(appContext)
            TechniqueRegistry.load(appContext)
            OccasionRegistry.load(
                runCatching { a.open("seed/occasions.json").bufferedReader().use { it.readText() } }
                    .getOrDefault("[]")
            )
        }.start()
    }
}
