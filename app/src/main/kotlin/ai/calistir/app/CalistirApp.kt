package ai.calistir.app

import ai.calistir.app.security.SecurityCore
import android.app.Application
import android.os.Handler
import android.os.Looper

class CalistirApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val main = Handler(Looper.getMainLooper())
        // Provision off the main thread so the first frame never waits on a KDF.
        SecurityCore.provision { action -> main.post(action) }
    }
}
