package com.example.eyeplant.utils
import com.android.volley.*
import com.android.volley.toolbox.HttpHeaderParser
import java.io.*
import java.lang.Exception
import java.nio.charset.Charset
    open class VolleyMultipartRequest(
        method: Int,
        url: String,
        private val listener: Response.Listener<NetworkResponse>,
        errorListener: Response.ErrorListener
    ) : Request<NetworkResponse>(method, url, errorListener) {

        open fun getByteData(): Map<String, DataPart> = HashMap()

        override fun getHeaders(): Map<String, String> {
            return HashMap()
        }

        override fun getBodyContentType(): String {
            return "multipart/form-data;boundary=$boundary"
        }

        override fun getBody(): ByteArray {
            val bos = ByteArrayOutputStream()
            val dos = DataOutputStream(bos)

            try {
                for ((key, data) in getByteData()) {
                    buildPart(dos, key, data)
                }

                // End boundary
                dos.writeBytes("--$boundary--\r\n")
            } catch (e: IOException) {
                e.printStackTrace()
            }

            return bos.toByteArray()
        }

        override fun parseNetworkResponse(response: NetworkResponse): Response<NetworkResponse> {
            return try {
                Response.success(response, HttpHeaderParser.parseCacheHeaders(response))
            } catch (e: Exception) {
                Response.error(ParseError(e))
            }
        }

        override fun deliverResponse(response: NetworkResponse) {
            listener.onResponse(response)
        }

        private fun buildPart(dos: DataOutputStream, key: String, data: DataPart) {
            try {
                dos.writeBytes("--$boundary\r\n")
                dos.writeBytes("Content-Disposition: form-data; name=\"$key\"; filename=\"${data.fileName}\"\r\n")
                dos.writeBytes("Content-Type: ${data.type}\r\n\r\n")
                dos.write(data.content)
                dos.writeBytes("\r\n")
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

        data class DataPart(
            val fileName: String,
            val content: ByteArray,
            val type: String = "application/octet-stream"
        )

        companion object {
            private val boundary = "apiclient-${System.currentTimeMillis()}"
        }
    }

