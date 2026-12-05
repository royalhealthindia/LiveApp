package com.mylive.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import com.pedro.common.ConnectChecker
import com.pedro.encoder.input.video.CameraHelper
import com.pedro.library.rtmp.RtmpCamera2
import com.pedro.library.view.OpenGlView

class MainActivity : AppCompatActivity(), ConnectChecker, SurfaceHolder.Callback {

    private lateinit var glView: OpenGlView
    private lateinit var tvStatus: TextView
    private lateinit var etServer: EditText
    private lateinit var etKey: EditText
    private lateinit var swNoise: SwitchCompat
    private lateinit var btnLive: Button
    private lateinit var btnSwitch: Button
    private lateinit var btnMute: Button

    private var camera: RtmpCamera2? = null
    private var muted = false

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            initCamera()
        } else {
            Toast.makeText(this, "कैमरा और माइक की अनुमति ज़रूरी है", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)

        glView = findViewById(R.id.glView)
        tvStatus = findViewById(R.id.tvStatus)
        etServer = findViewById(R.id.etServer)
        etKey = findViewById(R.id.etKey)
        swNoise = findViewById(R.id.swNoise)
        btnLive = findViewById(R.id.btnLive)
        btnSwitch = findViewById(R.id.btnSwitch)
        btnMute = findViewById(R.id.btnMute)

        btnLive.setOnClickListener { toggleLive() }
        btnSwitch.setOnClickListener {
            try { camera?.switchCamera() } catch (e: Exception) {
                Toast.makeText(this, "कैमरा नहीं बदल पाया", Toast.LENGTH_SHORT).show()
            }
        }
        btnMute.setOnClickListener { toggleMute() }

        val needed = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (needed.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            initCamera()
        } else {
            permLauncher.launch(needed)
        }
    }

    private fun initCamera() {
        if (camera != null) return
        camera = RtmpCamera2(glView, this)
        glView.holder.addCallback(this)
        if (glView.holder.surface.isValid) {
            camera?.startPreview()
        }
    }

    private fun toggleLive() {
        val cam = camera ?: return
        if (cam.isStreaming) {
            cam.stopStream()
            btnLive.text = "लाइव शुरू करें"
            swNoise.isEnabled = true
            setStatus("लाइव बंद")
            return
        }
        val server = etServer.text.toString().trim().trimEnd('/')
        val key = etKey.text.toString().trim()
        if (server.isEmpty() || key.isEmpty()) {
            Toast.makeText(this, "सर्वर URL और स्ट्रीम की भरें", Toast.LENGTH_SHORT).show()
            return
        }
        val audioOk = cam.prepareAudio(64 * 1024, 44100, true, true, swNoise.isChecked)
        val videoOk = cam.prepareVideo(
            1280, 720, 30, 2500 * 1024,
            CameraHelper.getCameraOrientation(this)
        )
        if (audioOk && videoOk) {
            if (muted) cam.disableAudio()
            cam.startStream("$server/$key")
            btnLive.text = "लाइव बंद करें"
            swNoise.isEnabled = false
            setStatus("कनेक्ट हो रहा है...")
        } else {
            Toast.makeText(this, "फोन यह क्वालिटी सपोर्ट नहीं करता", Toast.LENGTH_LONG).show()
        }
    }

    private fun toggleMute() {
        val cam = camera ?: return
        muted = !muted
        if (muted) {
            cam.disableAudio()
            btnMute.text = "अनम्यूट करें"
        } else {
            cam.enableAudio()
            btnMute.text = "म्यूट करें"
        }
    }

    private fun setStatus(text: String) {
        runOnUiThread { tvStatus.text = text }
    }

    // ---- ConnectChecker ----
    override fun onConnectionStarted(url: String) { setStatus("कनेक्ट हो रहा है...") }
    override fun onConnectionSuccess() { setStatus("🔴 लाइव चालू है") }
    override fun onConnectionFailed(reason: String) {
        runOnUiThread {
            camera?.stopStream()
            btnLive.text = "लाइव शुरू करें"
            swNoise.isEnabled = true
            tvStatus.text = "कनेक्शन फेल: $reason"
        }
    }
    override fun onNewBitrate(bitrate: Long) {}
    override fun onDisconnect() { setStatus("डिस्कनेक्ट हो गया") }
    override fun onAuthError() { setStatus("ऑथ एरर: स्ट्रीम की जाँचें") }
    override fun onAuthSuccess() {}

    // ---- Surface ----
    override fun surfaceCreated(holder: SurfaceHolder) {
        camera?.startPreview()
    }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        camera?.let {
            if (it.isStreaming) it.stopStream()
            if (it.isOnPreview) it.stopPreview()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        camera?.let {
            if (it.isStreaming) it.stopStream()
            if (it.isOnPreview) it.stopPreview()
        }
    }
}
