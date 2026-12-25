package com.udin.converter

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.text.method.DigitsKeyListener
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.udin.converter.databinding.ActivityMainBinding
import com.udin.converter.databinding.DialogHintBinding
import com.udin.converter.databinding.DialogInfoBinding
import com.udin.converter.databinding.ItemHintTipBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

class MainActivity : AppCompatActivity() {

    companion object {
        private const val KEY_HEIGHT_RESULT = "height_result"
        private const val MAX_DISTANCE_METERS = 1000.0
        private const val MAX_ANGLE_DEGREES = 89.0
        private const val RESULT_TEXT_SP = 40f
        private const val EMPTY_TEXT_SP = 16f
        private const val KEY_BASE_ABOVE = "base_above"
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_INTRO_SEEN = "intro_seen"
    }

    private lateinit var binding: ActivityMainBinding
    private var infoDialog: AlertDialog? = null
    private val formatter by lazy {
        DecimalFormat("#.##", DecimalFormatSymbols.getInstance(resources.configuration.locales[0]))
    }
    private var lastCalculatedHeight: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Accept both decimal separators; the raw type keeps the numeric keypad.
        listOf(binding.inputDistance, binding.inputTopAngle, binding.inputBottomAngle).forEach { input ->
            input.keyListener = DigitsKeyListener.getInstance("0123456789.,")
            input.setRawInputType(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        }

        binding.btnCalculate.setOnClickListener { calculateHeight() }
        binding.inputBottomAngle.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculateHeight()
                true
            } else {
                false
            }
        }

        binding.btnToggleHint.setOnClickListener { showHintDialog() }

        binding.btnLanguage.setOnClickListener { showLanguageMenu() }

        binding.btnAbout.setOnClickListener { showAboutDialog() }

        showIntroIfNeeded()

        if (savedInstanceState?.getBoolean(KEY_BASE_ABOVE) == true) {
            binding.basePositionToggle.check(R.id.btn_base_above)
        }

        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_HEIGHT_RESULT)) {
            val height = savedInstanceState.getDouble(KEY_HEIGHT_RESULT)
            showResult(height)
        }
    }

    // Attached after saved input is restored, so a rotation does not clear the result.
    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        listOf(binding.inputDistance, binding.inputTopAngle, binding.inputBottomAngle).forEach { input ->
            input.doAfterTextChanged {
                clearErrors()
                clearResult()
            }
        }
        binding.basePositionToggle.addOnButtonCheckedListener { _, _, _ ->
            clearErrors()
            clearResult()
        }
    }

    override fun onDestroy() {
        infoDialog?.dismiss()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_BASE_ABOVE, binding.btnBaseAbove.isChecked)
        lastCalculatedHeight?.let { outState.putDouble(KEY_HEIGHT_RESULT, it) }
    }

    private fun showLanguageMenu() {
        val options = arrayOf(getString(R.string.lang_option_id), getString(R.string.lang_option_en))
        MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_UdinConverter_ProfileDialog)
            .setTitle(R.string.language_switcher_label)
            .setItems(options) { _, index ->
                setLanguage(if (index == 0) "id" else "en")
            }
            .show()
    }

    private fun showIntroIfNeeded() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        if (prefs.getBoolean(KEY_INTRO_SEEN, false)) return

        fun markSeen() = prefs.edit().putBoolean(KEY_INTRO_SEEN, true).apply()

        infoDialog = MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_UdinConverter_ProfileDialog)
            .setTitle(R.string.intro_title)
            .setView(infoView(getString(R.string.intro_body)))
            .setPositiveButton(R.string.intro_start) { _, _ -> markSeen() }
            .setOnCancelListener { markSeen() }
            .show()
    }

    private fun showAboutDialog() {
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        infoDialog = MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_UdinConverter_ProfileDialog)
            .setTitle(R.string.about_title)
            .setView(infoView(getString(R.string.about_body, version)))
            .setPositiveButton(R.string.dialog_close, null)
            .setNeutralButton(R.string.about_github) { _, _ -> openGithub() }
            .show()
    }

    private fun infoView(body: String): View {
        val info = DialogInfoBinding.inflate(layoutInflater)
        info.infoBody.text = body
        val toggle = info.languageToggle
        toggle.root.check(if (isIndonesian()) R.id.btn_lang_id else R.id.btn_lang_en)
        toggle.btnLangId.setOnClickListener { setLanguage("id") }
        toggle.btnLangEn.setOnClickListener { setLanguage("en") }
        return info.root
    }

    // Android may report Indonesian by its old code, "in".
    private fun isIndonesian() = resources.configuration.locales[0].language in setOf("id", "in")

    // Recreates the activity; inputs and the result are restored from saved state.
    private fun setLanguage(languageTag: String) =
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag))

    private fun openGithub() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.about_github_url))))
        } catch (e: ActivityNotFoundException) {
            showError(getString(R.string.error_no_browser))
        }
    }

    private fun showHintDialog() {
        val dialogBinding = DialogHintBinding.inflate(layoutInflater)
        populateHintTips(dialogBinding)

        MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_UdinConverter_ProfileDialog)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.dialog_close) { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun populateHintTips(dialogBinding: DialogHintBinding) {
        val icons = resources.getStringArray(R.array.hint_tip_icons)
        val titles = resources.getStringArray(R.array.hint_tip_titles)
        val descriptions = resources.getStringArray(R.array.hint_tip_descriptions)

        icons.indices.forEach { i ->
            val item = ItemHintTipBinding.inflate(layoutInflater, dialogBinding.hintTipList, false)
            item.tipIcon.text = icons[i]
            item.tipTitle.text = titles[i]
            item.tipDescription.text = descriptions[i]
            dialogBinding.hintTipList.addView(item.root)
        }
    }

    private fun calculateHeight() {
        val distance = TreeHeight.parseDecimal(binding.inputDistance.text.toString())
        val topAngle = TreeHeight.parseDecimal(binding.inputTopAngle.text.toString())
        val bottomAngle = TreeHeight.parseDecimal(binding.inputBottomAngle.text.toString())

        clearErrors()
        if (distance == null || distance <= 0 || distance > MAX_DISTANCE_METERS) {
            showFieldError(binding.layoutDistance, R.string.error_invalid_distance)
            return
        }
        if (topAngle == null || topAngle !in 0.0..MAX_ANGLE_DEGREES) {
            showFieldError(binding.layoutTopAngle, R.string.error_invalid_top_angle)
            return
        }
        if (bottomAngle == null || bottomAngle !in 0.0..MAX_ANGLE_DEGREES) {
            showFieldError(binding.layoutBottomAngle, R.string.error_invalid_bottom_angle)
            return
        }

        val base = if (binding.btnBaseAbove.isChecked) BasePosition.ABOVE_EYE else BasePosition.BELOW_EYE
        val height = TreeHeight.calculate(distance, topAngle, bottomAngle, base)
        if (height <= 0) {
            val message =
                if (base == BasePosition.ABOVE_EYE) R.string.error_angle_order else R.string.error_zero_height
            showFieldError(binding.layoutTopAngle, message)
            return
        }
        showResult(height)
        WindowCompat.getInsetsController(window, binding.root).hide(WindowInsetsCompat.Type.ime())
        binding.resultCard.post {
            binding.resultCard.requestRectangleOnScreen(
                Rect(0, 0, binding.resultCard.width, binding.resultCard.height)
            )
        }
    }

    private fun showResult(height: Double) {
        lastCalculatedHeight = height
        binding.textResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, RESULT_TEXT_SP)
        binding.textResult.text = getString(R.string.result_value_format, formatter.format(height))
    }

    // An old height next to changed inputs would be misleading.
    private fun clearResult() {
        if (lastCalculatedHeight == null) return
        lastCalculatedHeight = null
        binding.textResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, EMPTY_TEXT_SP)
        binding.textResult.setText(R.string.result_default)
    }

    private fun showFieldError(field: TextInputLayout, messageRes: Int) {
        clearResult()
        field.error = getString(messageRes)
        field.editText?.requestFocus()
    }

    private fun clearErrors() {
        listOf(binding.layoutDistance, binding.layoutTopAngle, binding.layoutBottomAngle).forEach {
            it.error = null
            it.isErrorEnabled = false
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
