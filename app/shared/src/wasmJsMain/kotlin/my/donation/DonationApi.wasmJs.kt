@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package my.donation

@JsFun(
    """
    (callback) => {
      const input = document.createElement('input');
      input.type = 'file';
      input.accept = 'image/*';
      input.onchange = () => {
        const file = input.files && input.files[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => callback(reader.result);
        reader.readAsDataURL(file);
      };
      input.click();
    }
    """,
)
private external fun pickImageAsBase64Internal(callback: (JsString) -> Unit)

actual fun pickImageAsBase64(onResult: (String) -> Unit) {
    pickImageAsBase64Internal { value -> onResult(value.toString()) }
}

@JsFun("() => new Date().toISOString()")
private external fun nowTimestampInternal(): JsString

actual fun nowTimestamp(): String = nowTimestampInternal().toString()

@JsFun("(text) => { navigator.clipboard.writeText(text); }")
private external fun copyToClipboardInternal(text: JsString)

actual fun copyToClipboard(text: String) {
    copyToClipboardInternal(text.toJsString())
}
