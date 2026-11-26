package my.donation

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader
import kotlin.js.Date

actual fun pickImageAsBase64(onResult: (String) -> Unit) {
    val input = document.createElement("input") as HTMLInputElement
    input.type = "file"
    input.accept = "image/*"
    input.onchange = {
        val file = input.files?.item(0)
        if (file != null) {
            val reader = FileReader()
            reader.onload = {
                val result = reader.result
                if (result is String) {
                    onResult(result)
                }
            }
            reader.readAsDataURL(file)
        }
    }
    input.click()
}

actual fun nowTimestamp(): String = Date().toISOString()

actual fun copyToClipboard(text: String) {
    window.navigator.clipboard.writeText(text)
}
