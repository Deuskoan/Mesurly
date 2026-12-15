package cat.mesurly

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.view.inputmethod.InputMethodManager
import java.math.BigDecimal

class MainActivity : Activity() {
    private lateinit var values: Array<EditText>
    private lateinit var choices: Array<RadioButton>
    private lateinit var drawingUnit: Spinner
    private lateinit var realUnit: Spinner
    private lateinit var error: TextView
    private var fixedField = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        values = arrayOf(
            findViewById(R.id.scale_value),
            findViewById(R.id.drawing_value),
            findViewById(R.id.real_value)
        )
        choices = arrayOf(
            findViewById(R.id.select_scale),
            findViewById(R.id.select_drawing),
            findViewById(R.id.select_real)
        )
        drawingUnit = findViewById(R.id.drawing_unit)
        realUnit = findViewById(R.id.real_unit)
        error = findViewById(R.id.error)

        for (choice in choices) {
            choice.setOnClickListener {
                setFixedField(choices.indexOf(choice))
            }
        }

        findViewById<View>(R.id.calculate).setOnClickListener { calculate() }
        findViewById<View>(R.id.clear).setOnClickListener { clearUnfixedFields() }
        findViewById<View>(R.id.reset).setOnClickListener { reset() }
    }

    override fun onRestoreInstanceState(state: Bundle) {
        super.onRestoreInstanceState(state)
        setFixedField(state.getInt(STATE_FIXED_FIELD, -1))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_FIXED_FIELD, fixedField)
        super.onSaveInstanceState(outState)
    }

    private fun setFixedField(index: Int) {
        fixedField = index
        choices.forEachIndexed { i, choice -> choice.isChecked = i == fixedField }
        values.forEachIndexed { i, value ->
            val editable = i != fixedField
            value.isEnabled = editable
            value.isFocusable = editable
            value.isFocusableInTouchMode = editable
        }
        drawingUnit.isEnabled = fixedField != DRAWING_FIELD || values[DRAWING_FIELD].text.isEmpty()
        realUnit.isEnabled = fixedField != REAL_FIELD || values[REAL_FIELD].text.isEmpty()
        if (fixedField >= 0) {
            values[fixedField].clearFocus()
            val keyboard = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            keyboard.hideSoftInputFromWindow(values[fixedField].windowToken, 0)
        }
    }

    private fun calculate() {
        val entered = values.map { it.text.toString().trim() }
        val missing = entered.indices.filter { entered[it].isEmpty() }
        if (missing.size != 1) {
            showError(R.string.fill_exactly_two)
            return
        }

        val numbers = arrayOfNulls<BigDecimal>(values.size)
        for (i in entered.indices) {
            if (i == missing.single()) continue
            val text = entered[i].replace(',', '.')
            val number = if (text.length <= MAX_INPUT_LENGTH && NUMBER_PATTERN.matches(text)) {
                text.toBigDecimalOrNull()
            } else {
                null
            }
            if (number == null || number.signum() <= 0) {
                showError(R.string.invalid_number)
                return
            }
            numbers[i] = number
        }

        val drawing = ScaleCalculator.Unit.entries[drawingUnit.selectedItemPosition]
        val real = ScaleCalculator.Unit.entries[realUnit.selectedItemPosition]
        val result = try {
            when (missing.single()) {
                SCALE_FIELD -> ScaleCalculator.scale(
                    requireNotNull(numbers[DRAWING_FIELD]), drawing,
                    requireNotNull(numbers[REAL_FIELD]), real
                )
                DRAWING_FIELD -> ScaleCalculator.drawing(
                    requireNotNull(numbers[SCALE_FIELD]),
                    requireNotNull(numbers[REAL_FIELD]), real, drawing
                )
                else -> ScaleCalculator.real(
                    requireNotNull(numbers[SCALE_FIELD]),
                    requireNotNull(numbers[DRAWING_FIELD]), drawing, real
                )
            }.stripTrailingZeros()
        } catch (_: ArithmeticException) {
            showError(R.string.result_too_large)
            return
        }

        if (result.precision() - result.scale() > MAX_RESULT_DIGITS ||
            result.scale() > MAX_RESULT_DIGITS
        ) {
            showError(R.string.result_too_large)
            return
        }

        values[missing.single()].setText(result.toPlainString())
        setFixedField(fixedField)
        error.visibility = View.GONE
    }

    private fun clearUnfixedFields() {
        values.forEachIndexed { i, value ->
            if (i != fixedField) value.text.clear()
        }
        error.visibility = View.GONE
    }

    private fun reset() {
        values.forEach { it.text.clear() }
        drawingUnit.setSelection(0)
        realUnit.setSelection(0)
        setFixedField(NO_FIXED_FIELD)
        error.visibility = View.GONE
    }

    private fun showError(message: Int) {
        error.setText(message)
        error.visibility = View.VISIBLE
    }

    companion object {
        private const val STATE_FIXED_FIELD = "fixed_field"
        private const val NO_FIXED_FIELD = -1
        private const val SCALE_FIELD = 0
        private const val DRAWING_FIELD = 1
        private const val REAL_FIELD = 2
        private const val MAX_INPUT_LENGTH = 100
        private const val MAX_RESULT_DIGITS = 100
        private val NUMBER_PATTERN = Regex("[0-9]+(\\.[0-9]*)?|\\.[0-9]+")
    }
}
