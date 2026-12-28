package otus.gpb.homework.activities

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var textViewName: TextView
    private lateinit var textViewSurname: TextView
    private lateinit var textViewAge: TextView

    private var selectedImageUri: Uri? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            imageView.setImageResource(R.drawable.cat)
        } else {
            if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                showSettingsDialog()
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { populateImage(it) }
    }

    private val fillFormLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val data = result.data ?: return@registerForActivityResult
            val name = data.getStringExtra(FillFormActivity.EXTRA_NAME).orEmpty()
            val surname = data.getStringExtra(FillFormActivity.EXTRA_LASTNAME).orEmpty()
            val age = data.getStringExtra(FillFormActivity.EXTRA_AGE).orEmpty()

            if (name.isNotEmpty()) {
                textViewName.text = name
            }
            if (surname.isNotEmpty()) {
                textViewSurname.text = surname
            }
            if (age.isNotEmpty()) {
                textViewAge.text = age
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)
        imageView = findViewById(R.id.imageview_photo)
        textViewName = findViewById(R.id.textview_name)
        textViewSurname = findViewById(R.id.textview_surname)
        textViewAge = findViewById(R.id.textview_age)

        imageView.setOnClickListener {
            showPhotoChoiceDialog()
        }

        findViewById<Button>(R.id.button4).setOnClickListener {
            val intent = Intent(this, FillFormActivity::class.java)
            fillFormLauncher.launch(intent)
        }

        findViewById<Toolbar>(R.id.toolbar).apply {
            inflateMenu(R.menu.menu)
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.send_item -> {
                        openSenderApp()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun showPhotoChoiceDialog() {
        val items = arrayOf(getString(R.string.Make_Photo), getString(R.string.Select_Photo))
        AlertDialog.Builder(this)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> handleCameraAction()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun handleCameraAction() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                imageView.setImageResource(R.drawable.cat)
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showRationaleDialog()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun showRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle("Доступ к камере")
            .setMessage("Разрешение на использование камеры необходимо для создания фотографии профиля.")
            .setPositiveButton("Дать доступ") { dialog, _ ->
                dialog.dismiss()
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Доступ к камере заблокирован")
            .setMessage("Для съемки фото предоставьте разрешение камере в настройках приложения.")
            .setPositiveButton("Открыть настройки") { dialog, _ ->
                dialog.dismiss()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .show()
    }

    /**
     * Используйте этот метод чтобы отобразить картинку полученную из медиатеки в ImageView
     */
    private fun populateImage(uri: Uri) {
        selectedImageUri = uri
        val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(uri))
        imageView.setImageBitmap(bitmap)
    }

    private fun openSenderApp() {
        val nameText = textViewName.text.toString()
        val surnameText = textViewSurname.text.toString()
        val ageText = textViewAge.text.toString()
        val textContent = "$nameText $surnameText $ageText".trim()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (selectedImageUri != null) "image/*" else "text/plain"
            putExtra(Intent.EXTRA_TEXT, textContent)
            selectedImageUri?.let { uri ->
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            setPackage("org.telegram.messenger")
        }

        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Telegram application is not installed
        }
    }
}