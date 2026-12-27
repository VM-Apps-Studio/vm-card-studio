package com.vmapps.cardstudio

import android.app.Application
import com.vmapps.cardstudio.core.data.CardProjectRepository
import com.vmapps.cardstudio.core.data.PhotoStorageHelper
import com.vmapps.cardstudio.core.data.PreferencesRepository
import com.vmapps.cardstudio.core.data.ProjectStorage
import com.vmapps.cardstudio.core.data.TemplateBundleCodec
import com.vmapps.cardstudio.core.engine.CardExportRenderer

class VmCardStudioApp : Application() {
    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var projectRepository: CardProjectRepository
        private set

    lateinit var photoStorageHelper: PhotoStorageHelper
        private set

    lateinit var exportRenderer: CardExportRenderer
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
        photoStorageHelper = PhotoStorageHelper(this)
        exportRenderer = CardExportRenderer(this)
        val storage = ProjectStorage(this)
        val codec = TemplateBundleCodec(this, storage)
        projectRepository = CardProjectRepository(storage, codec)
    }
}
