package br.com.wallmeter

import android.app.Application

class WallMeterApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}
