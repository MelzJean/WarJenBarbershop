package com.business.haircut.warjenbarbershop

import android.app.Application
import com.business.haircut.warjenbarbershop.core.di.AppContainer

class WarJenApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
