package com.example.eyeplant.utils

import android.content.Context
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.io.File
import java.lang.reflect.Method

class ImageHandling {
    constructor(){}
    fun uploadImage(file: File, context: Context, onSuccess: (JSONObject) -> Unit, onError: (VolleyError) -> Unit) {
        val url = "http://your_server_ip:your_port/buatmodel"

        val requestQueue = Volley.newRequestQueue(context)

        val request = object : VolleyMultipartRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                val json = JSONObject(String(response.data))
                onSuccess(json)
            },
            Response.ErrorListener { error ->
                onError(error)
            }
        ) {
            override fun getByteData(): Map<String, DataPart> {
                val params = HashMap<String, DataPart>()
                params["file"] = DataPart(file.name, file.readBytes(), "image/jpeg")
                return params
            }
        }

        requestQueue.add(request)
    }

}