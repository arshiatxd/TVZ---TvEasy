package com.tveasy.app.ui

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.tveasy.app.util.LocaleHelper

abstract class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }
}
