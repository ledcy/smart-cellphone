package com.example.smart_cellphone

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import org.json.JSONObject
import io.socket.client.Socket

class MainActivity : AppCompatActivity() {

    private lateinit var estado: TextView
    private lateinit var ultima: TextView
    private lateinit var btnRefresh: ImageButton
    private lateinit var btnConnectSync: MaterialButton
    private lateinit var txtFrecuencia: TextView
    private lateinit var txtOxigeno: TextView
    private lateinit var txtPasos: TextView
    private lateinit var txtBateria: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        estado = findViewById(R.id.tvConnectionStatus)
        ultima = findViewById(R.id.tvLastSyncValue)
        btnRefresh = findViewById(R.id.btnRefresh)
        btnConnectSync = findViewById(R.id.btnConnectSync)

        txtFrecuencia = findViewById(R.id.tvHeartRate)
        txtOxigeno = findViewById(R.id.tvSpo2)
        txtPasos = findViewById(R.id.tvSteps)
        txtBateria = findViewById(R.id.tvBattery)

        conectarSocket()

        btnRefresh.setOnClickListener {
            SocketManager.socket.emit("solicitarDatos")
        }

        btnConnectSync.setOnClickListener {
            SocketManager.socket.emit("solicitarDatos")
        }
    }

    private fun conectarSocket() {
        SocketManager.socket.connect()

        SocketManager.socket.on(Socket.EVENT_CONNECT) {
            runOnUiThread {
                estado.text = "Conectado"
            }
        }

        SocketManager.socket.on(Socket.EVENT_DISCONNECT) {
            runOnUiThread {
                estado.text = "Desconectado"
            }
        }

        SocketManager.socket.on("watchUpdate") { args ->
            try {
                val data = JSONObject(args[0].toString())

                val heart = data.getInt("Frecuencia")
                val spo2 = data.getInt("oxigeno")
                val steps = data.getInt("pasos")
                val battery = data.getInt("bateria")
                val hora = data.getString("hora")

                runOnUiThread {
                    ultima.text = hora
                    txtFrecuencia.text = "$heart bpm"
                    txtOxigeno.text = "$spo2 %"
                    txtPasos.text = "$steps"
                    txtBateria.text = "$battery %"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        SocketManager.socket.disconnect()
    }
}