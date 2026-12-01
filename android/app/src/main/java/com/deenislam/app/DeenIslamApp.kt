package com.deenislam.app

import android.app.Application
import com.deenislam.app.data.SupabaseClient

class DeenIslamApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Supabase client is a singleton — initialized lazily on first use
        SupabaseClient.init()
    }
}
