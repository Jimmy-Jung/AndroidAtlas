// 정준영 · 2026-12-21
package org.androidatlas.runtime

import android.app.ActivityManager
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import android.os.Trace
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import java.io.File

private fun mark(event: String) {
    Log.i("RuntimeLab", "${SystemClock.uptimeMillis()} pid=${Process.myPid()} " +
        "uid=${Process.myUid()} thread=${Thread.currentThread().name} $event")
}

class LabApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        mark("Application.create")
        File(filesDir, "marker.txt").writeText("RuntimeLab\n")
    }
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mark("Activity.create restored=${savedInstanceState != null}")
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 130, 36, 30)
        }
        val toggle = Button(this).apply {
            id = R.id.toggle
            text = "화면 닫기 / 열기"
            setOnClickListener {
                val fragment = supportFragmentManager.findFragmentByTag("lab") ?: return@setOnClickListener
                val change = supportFragmentManager.beginTransaction()
                if (fragment.isDetached) change.attach(fragment) else change.detach(fragment)
                change.commitNow()
            }
        }
        container.addView(toggle)
        container.addView(FrameLayout(this).apply { id = R.id.host })
        setContentView(container)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.host, InputFragment(), "lab").commitNow()
        }
    }
}

class InputFragment : Fragment() {
    private var count by mutableIntStateOf(0)
    private val main = Handler(Looper.getMainLooper())
    private val identify get() = Integer.toHexString(System.identityHashCode(this))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        count = savedInstanceState?.getInt("count") ?: 0
        mark("Fragment.create f=$identify count=$count")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("count", count)
        mark("Fragment.save count=$count")
    }

    override fun onCreateView(inflater: LayoutInflater, parent: ViewGroup?, state: Bundle?): View {
        val context = inflater.context
        val layout = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val input = Button(context).apply {
            id = R.id.enter
            text = "12 + 입력"
            setOnClickListener { acceptInput() }
        }
        layout.addView(input)
        val compose = ComposeView(context).apply {
            id = R.id.compose
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                DisposableEffect(Unit) {
                    mark("compose.enter")
                    onDispose { mark("compose.dispose") }
                }
                val display = if (count == 0) "0" else "12 + ($count)"
                MaterialTheme {
                    Column {
                        Text("Compose $display", modifier = Modifier.testTag("formula"),
                            style = MaterialTheme.typography.titleLarge)
                        AndroidView(
                            factory = { ctx ->
                                mark("view.factory")
                                TextView(ctx).apply {
                                    id = R.id.readout
                                    textSize = 22f
                                    isSaveEnabled = false
                                }
                            },
                            onRelease = { mark("view.release") },
                            update = {
                                it.text = "View $display"
                                mark("view.update $display")
                            }
                        )
                    }
                }
            }
        }
        layout.addView(compose)
        mark("Fragment.createView f=$identify compose=${System.identityHashCode(compose)}")
        return layout
    }

    private fun acceptInput() {
        count++
        val sequence = count
        val manager = requireContext().getSystemService(ActivityManager::class.java)
        mark("tap #$sequence")
        main.post {
            mark("call #$sequence")
            Trace.beginSection("Lab.runningProcesses")
            val processes = try {
                manager.runningAppProcesses
            } finally {
                Trace.endSection()
            }
            val own = processes?.firstOrNull { it.pid == Process.myPid() }
            mark("return #$sequence importance=${own?.importance}")
        }
        mark("posted #$sequence")
    }

    override fun onDestroyView() {
        mark("Fragment.destroyView f=$identify")
        super.onDestroyView()
    }

    override fun onDestroy() {
        mark("Fragment.destroy f=$identify")
        super.onDestroy()
    }
}
