package com.tveasy.app.ui

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import com.tveasy.app.util.LocaleHelper

abstract class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun applyOverrideConfiguration(overrideConfiguration: Configuration?) {
        if (overrideConfiguration != null) {
            LocaleHelper.applyToConfig(overrideConfiguration, baseContext ?: this)
        }
        super.applyOverrideConfiguration(overrideConfiguration)
    }
}
