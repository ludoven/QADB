package com.ludoven.adbtool.viewmodel

import androidx.lifecycle.viewModelScope
import com.ludoven.adbtool.util.AdbTool
import com.ludoven.adbtool.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class KeyEventRecord(
    val code: Int,
    val name: String,
    val sentAt: String = ""
) {
    val adbCommand: String = "adb shell input keyevent $code"
    val displayText: String = "$name ($code)"
}

class KeyEventViewModel : BaseViewModel() {
    companion object {
        internal fun keyEventDeviceActionsEnabled(deviceId: String?): Boolean =
            !deviceId.isNullOrBlank()
    }

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    private val _recentKeyEvents = MutableStateFlow<List<KeyEventRecord>>(emptyList())
    val recentKeyEvents: StateFlow<List<KeyEventRecord>> = _recentKeyEvents.asStateFlow()

    private val _textInput = MutableStateFlow("")
    val textInput: StateFlow<String> = _textInput.asStateFlow()

    private val _isSendingText = MutableStateFlow(false)
    val isSendingText: StateFlow<Boolean> = _isSendingText.asStateFlow()

    private val _textSendMessage = MutableStateFlow<String?>(null)
    val textSendMessage: StateFlow<String?> = _textSendMessage.asStateFlow()

    fun clearRecentKeyEvents() {
        _recentKeyEvents.value = emptyList()
    }

    fun updateTextInput(text: String) {
        _textInput.value = text
        _textSendMessage.value = null
    }

    fun sendText(deviceId: String?) {
        val text = _textInput.value.trim()
        when {
            deviceId.isNullOrBlank() -> _textSendMessage.value = tr("key_event.no_device_connected")
            text.isBlank() -> _textSendMessage.value = tr("key_event.text_cannot_be_empty")
            else -> viewModelScope.launch {
                _isSendingText.value = true
                val result = withContext(Dispatchers.IO) {
                    AdbTool.inputTextAsync(text, deviceId)
                }
                _textSendMessage.value = if (result.success) {
                    _textInput.value = ""
                    tr("key_event.text_sent_to_device")
                } else {
                    result.errorMessage ?: result.output.ifBlank { tr("key_event.send_failed") }
                }
                _isSendingText.value = false
            }
        }
    }

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showToast = MutableStateFlow(false)
    val showToast: StateFlow<Boolean> = _showToast.asStateFlow()

    private fun showToastMessage(message: String) {
        viewModelScope.launch {
            _toastMessage.value = message
            _showToast.value = true
            delay(2000)
            _showToast.value = false
            _toastMessage.value = null
        }
    }

    /**
     * 发送按键事件
     * @param keyCode Android KeyEvent KeyCode 值
     * @param keyName 用于显示的按键名称
     */
    fun sendKeyEvent(keyCode: Int, keyName: String = keyCode.toString()) {
        if (!ensureDeviceSelected()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    AdbTool.execShell("input keyevent $keyCode")
                }
                recordKeyEvent(keyCode, keyName)
                showToastMessage(tr("key_event.sent", keyName))
            } catch (e: Exception) {
                showToastMessage(tr("key_event.send_failed_2", e.message))
            }
        }
    }

    /**
     * 长按按键事件
     * @param keyCode Android KeyEvent KeyCode 值
     * @param durationMs 长按时长（毫秒）
     * @param keyName 用于显示的按键名称
     */
    fun sendLongPressEvent(keyCode: Int, durationMs: Long, keyName: String = keyCode.toString()) {
        if (!ensureDeviceSelected()) return
        if (durationMs <= 0) {
            showToastMessage(tr("key_event.long_press_duration_must_be_greater_than"))
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    AdbTool.execShell("input keyevent --longpress $keyCode")
                }
                recordKeyEvent(keyCode, tr("key_event.long_press_ms", keyName, durationMs))
                showToastMessage(tr("key_event.sent_long_press_ms", keyName, durationMs))
            } catch (e: Exception) {
                showToastMessage(tr("key_event.send_failed_2", e.message))
            }
        }
    }

    /**
     * 通过自定义 KeyCode 发送按键
     * @param keyCodeStr 用户输入的 KeyCode 字符串
     */
    fun sendCustomKeyEvent(keyCodeStr: String) {
        val keyCode = keyCodeStr.trim().toIntOrNull()
        if (keyCode == null) {
            showToastMessage(tr("key_event.enter_a_valid_numeric_keycode"))
            return
        }
        sendKeyEvent(keyCode, "KeyCode($keyCode)")
    }

    private fun ensureDeviceSelected(): Boolean {
        if (keyEventDeviceActionsEnabled(AdbTool.selectDeviceId)) return true
        showToastMessage(tr("key_event.no_device_connected"))
        return false
    }

    private fun recordKeyEvent(keyCode: Int, keyName: String) {
        _recentKeyEvents.value = (listOf(KeyEventRecord(keyCode, keyName, LocalTime.now().format(timeFormatter))) + _recentKeyEvents.value).take(10)
    }
}
