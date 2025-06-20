package com.cloud.paramedics.utils

import android.util.Log
import com.cloud.paramedics.utils.AppUtils.BASE_URL
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import io.socket.engineio.client.transports.WebSocket
import org.json.JSONObject
import java.net.URISyntaxException

/**
 * Manages a singleton Socket.IO client for real-time event communication.
 *
 * Use setSocket(), establishConnection(), and closeConnection() to control the socket lifecycle.
 */
object SocketHandler {

    lateinit var mSocket: Socket

    @Synchronized
    fun setSocket() {
        try {
            val options = IO.Options.builder()
                .setTransports(arrayOf(WebSocket.NAME))

                .setPath("/socket.io/")
                .build()

            mSocket = IO.socket(BASE_URL, options)
        } catch (e: URISyntaxException) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun getSocket(): Socket {
        return mSocket
    }

    @Synchronized
    fun establishConnection() {
        // mSocket.connect()

        mSocket.connect()

        mSocket
            .on(Socket.EVENT_CONNECT, onConnect)
            .on("CC_notify", onObjectEvent)
            .on(Socket.EVENT_DISCONNECT, onDisconnect)

    }

    @Synchronized
    fun closeConnection() {
        mSocket.disconnect()
    }

    private val onConnect =
        Emitter.Listener { Log.e("SOCKET_TEST", "CONNECTION SUCCESSFULL") }

    private val onObjectEvent =
        Emitter.Listener { args ->
            Log.e("onObjectEvent", (args[0] as JSONObject).toString())
        }

    private val onDisconnect =
        Emitter.Listener { Log.e("SOCKET_TEST", "DISCONNECTION SUCCESSFULL") }


    private val onError =
        Emitter.Listener { args -> Log.e("SOCKET_TEST", "CONNECTION FAIL $args") }


}