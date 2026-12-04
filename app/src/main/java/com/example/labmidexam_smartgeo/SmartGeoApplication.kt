package com.example.labmidexam_smartgeo

import android.app.Application
import android.content.Context
import com.example.labmidexam_smartgeo.data.repository.LandmarkRepository
import org.osmdroid.config.Configuration

class SmartGeoApplication : Application() {

    lateinit var repository: LandmarkRepository
        private set

    override fun onCreate() {
        super.onCreate()

        // Configure osmdroid user agent & preferences compliant with OpenStreetMap tile policy
        val ctx = applicationContext
        val prefs = ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        val config = Configuration.getInstance()
        config.load(ctx, prefs)
        config.userAgentValue = "SmartGeoApp_CSE489_22299351/1.0 (Android; student22299351@labs.anontech.info)"

        repository = LandmarkRepository(this)
        repository.scheduleSyncWorker()
    }
}
