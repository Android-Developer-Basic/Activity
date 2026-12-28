package otus.gpb.homework.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class FillFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fill_form)

        val edName = findViewById<EditText>(R.id.edName)
        val edLastName = findViewById<EditText>(R.id.edLastName)
        val edAge = findViewById<EditText>(R.id.edAge)
        val btnApply = findViewById<Button>(R.id.btnApply)

        btnApply.setOnClickListener {
            val intent = Intent().apply {
                putExtra(EXTRA_NAME, edName.text.toString())
                putExtra(EXTRA_LASTNAME, edLastName.text.toString())
                putExtra(EXTRA_AGE, edAge.text.toString())
            }
            setResult(RESULT_OK, intent)
            finish()
        }
    }

    companion object {
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_LASTNAME = "extra_lastname"
        const val EXTRA_AGE = "extra_age"
    }
}