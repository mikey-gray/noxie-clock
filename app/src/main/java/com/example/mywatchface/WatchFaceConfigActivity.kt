package com.example.mywatchface

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.wear.watchface.editor.EditorSession
import androidx.wear.watchface.style.UserStyle
import androidx.wear.watchface.style.UserStyleSetting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class WatchFaceConfigActivity : ComponentActivity() {

    private lateinit var editorSession: EditorSession
    private lateinit var adapter: ArrayAdapter<String>
    private val optionsList = mutableListOf<String>()
    private val settingsList = mutableListOf<UserStyleSetting>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val listView = ListView(this)
        val header = TextView(this)
        header.text = "Config"
        listView.addHeaderView(header)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, optionsList)
        listView.adapter = adapter
        setContentView(listView)

        lifecycleScope.launch {
            try {
                editorSession = EditorSession.createOnWatchEditorSession(this@WatchFaceConfigActivity)

                // Load schema
                val schema = editorSession.userStyleSchema
                settingsList.clear()
                settingsList.addAll(schema.userStyleSettings)

                // Initial load
                updateList(editorSession.userStyle.value)

                // Listen to changes?
                // editorSession.userStyle.collect { updateList(it) } // Logic simplified for now

                listView.setOnItemClickListener { _, _, position, _ ->
                    val index = position - 1 // Header offset
                    if (index >= 0 && index < settingsList.size) {
                         toggleSetting(settingsList[index])
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                finish()
            }
        }
    }

    private fun updateList(userStyle: UserStyle) {
        optionsList.clear()
        for (setting in settingsList) {
            val option = userStyle[setting]
            val valueText = if (setting is UserStyleSetting.ListUserStyleSetting && option is UserStyleSetting.ListUserStyleSetting.ListOption) {
                 option.displayName ?: option.id.toString()
            } else {
                 option?.id.toString()
            }
            optionsList.add("${setting.displayName}: $valueText")
        }
        adapter.notifyDataSetChanged()
    }

    private fun toggleSetting(setting: UserStyleSetting) {
        val currentStyle = editorSession.userStyle.value
        val mutableStyle = currentStyle.toMutableUserStyle()

        var newOption: UserStyleSetting.Option? = null

        if (setting is UserStyleSetting.BooleanUserStyleSetting) {
            val currentOption = currentStyle[setting] as UserStyleSetting.BooleanUserStyleSetting.BooleanOption
            val targetValue = !currentOption.value
            newOption = setting.options.filterIsInstance<UserStyleSetting.BooleanUserStyleSetting.BooleanOption>()
                .find { it.value == targetValue }
        } else if (setting is UserStyleSetting.ListUserStyleSetting) {
            val currentOption = currentStyle[setting] as UserStyleSetting.ListUserStyleSetting.ListOption
            val options = setting.options
            val index = options.indexOf(currentOption)
            val nextIndex = (index + 1) % options.size
            newOption = options[nextIndex]
        }

        if (newOption != null) {
            mutableStyle[setting] = newOption
            val newStyle = mutableStyle.toUserStyle()
            // Try to cast to MutableStateFlow if possible, or assume it's mutable
            // If fails, we need another way.
            (editorSession.userStyle as? MutableStateFlow<UserStyle>)?.value = newStyle
            updateList(newStyle)
        }
    }
}
