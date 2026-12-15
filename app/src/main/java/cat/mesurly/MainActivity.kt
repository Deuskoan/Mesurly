package cat.mesurly

import android.app.Activity
import android.os.Bundle
import android.widget.RadioButton

class MainActivity : Activity() {
    private lateinit var choices: Array<RadioButton>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        choices = arrayOf(findViewById(R.id.select_scale), findViewById(R.id.select_real),
            findViewById(R.id.select_drawing))
        for (choice in choices) {
            choice.setOnClickListener {
                choices.forEach { it.isChecked = it === choice }
            }
        }
    }
}
