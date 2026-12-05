package com.example.repsmith

import android.app.Application

class RepsmithApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Library.setExtra(CustomStore.load(this))
    }
}