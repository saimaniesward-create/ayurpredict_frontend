package com.simats.medpredict

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import okhttp3.MultipartBody
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAge: EditText
    private lateinit var spinnerGender: AutoCompleteTextView
    private lateinit var etDob: EditText
    private lateinit var spinnerCountry: AutoCompleteTextView
    private lateinit var imgProfile: ImageView
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar

    private var selectedImageUri: Uri? = null

    private val GENDER_OPTIONS = arrayOf("Male", "Female", "Other")
    private val COUNTRY_OPTIONS = arrayOf(
        "India", "USA", "UK", "Canada", "Australia", "Singapore", "UAE",
        "Germany", "France", "Japan", "Sri Lanka", "Nepal", "Malaysia"
    )

    private var latestTmpUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            imgProfile.setImageURI(it)
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            latestTmpUri?.let { uri ->
                selectedImageUri = uri
                imgProfile.setImageURI(uri)
            }
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        // Initialize Views
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        spinnerGender = findViewById(R.id.spinnerGender)
        etDob = findViewById(R.id.etDob)
        etAge = findViewById(R.id.etAge)
        spinnerCountry = findViewById(R.id.spinnerCountry)
        imgProfile = findViewById(R.id.imgProfile)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)

        setupDropdowns()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnEditImage).setOnClickListener { pickImage() }

        etDob.setOnClickListener { showDatePicker() }

        loadCurrentProfile()

        btnSave.setOnClickListener { saveChanges() }
    }

    private fun setupDropdowns() {
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, GENDER_OPTIONS)
        spinnerGender.setAdapter(genderAdapter)

        val countryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, COUNTRY_OPTIONS)
        spinnerCountry.setAdapter(countryAdapter)
    }

    private fun pickImage() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Select Profile Photo")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> checkCameraPermissionAndOpen()
                1 -> imagePickerLauncher.launch("image/*")
            }
        }
        builder.show()
    }

    private fun checkCameraPermissionAndOpen() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        try {
            val tempFile = File.createTempFile("camera_img", ".jpg", externalCacheDir)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.provider",
                tempFile
            )
            latestTmpUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val formattedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
            etDob.setText(formattedDate)
            calculateAge(y, m, d)
        }, year, month, day).show()
    }

    private fun calculateAge(year: Int, month: Int, day: Int) {
        val dob = Calendar.getInstance()
        val today = Calendar.getInstance()

        dob.set(year, month, day)

        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)

        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--
        }

        etAge.setText(age.toString())
    }

    private fun loadCurrentProfile() {
        val prefs = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        if (userId == -1) return

        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.getProfile(userId).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!.user ?: return
                    etName.setText(user.name)
                    etEmail.setText(user.email)
                    etPhone.setText(user.phone ?: "")
                    spinnerGender.setText(user.gender ?: "", false)
                    etDob.setText(user.dob ?: "")
                    spinnerCountry.setText(user.country ?: "", false)

                    // Auto-calculate age if DOB exists
                    user.dob?.let { dobStr ->
                        try {
                            val parts = dobStr.split("-")
                            if (parts.size == 3) {
                                calculateAge(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                            }
                        } catch (e: Exception) {}
                    }

                    if (!user.profile_photo.isNullOrEmpty()) {
                        Glide.with(this@EditProfileActivity)
                            .load(user.profile_photo)
                            .placeholder(R.drawable.profile_user)
                            .into(imgProfile)
                    }
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@EditProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun saveChanges() {
        val nameStr = etName.text.toString().trim()
        val emailStr = etEmail.text.toString().trim()
        val phoneStr = etPhone.text.toString().trim()
        val genderStr = spinnerGender.text.toString().trim()
        val dobStr = etDob.text.toString().trim()
        val countryStr = spinnerCountry.text.toString().trim()

        if (nameStr.isEmpty()) {
            etName.error = "Name is required"
            return
        }

        val prefs = getSharedPreferences("medpredict_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        if (userId == -1) return

        // Prepare RequestBodies for Multipart
        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val nameBody = nameStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val emailBody = emailStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val phoneBody = phoneStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val genderBody = genderStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val dobBody = dobStr.toRequestBody("text/plain".toMediaTypeOrNull())
        val countryBody = countryStr.toRequestBody("text/plain".toMediaTypeOrNull())

        // Prepare Image Part if selected
        var imagePart: MultipartBody.Part? = null
        selectedImageUri?.let { uri ->
            val file = uriToFile(uri)
            if (file != null) {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                imagePart = MultipartBody.Part.createFormData("profile_photo", file.name, requestFile)
            }
        }

        progressBar.visibility = View.VISIBLE
        btnSave.isEnabled = false

        RetrofitClient.instance.updateProfile(
            userIdBody,
            nameBody,
            emailBody,
            phoneBody,
            genderBody,
            dobBody,
            countryBody,
            imagePart
        ).enqueue(object : Callback<okhttp3.ResponseBody> {
            override fun onResponse(call: Call<okhttp3.ResponseBody>, response: Response<okhttp3.ResponseBody>) {
                progressBar.visibility = View.GONE
                btnSave.isEnabled = true
                if (response.isSuccessful) {
                    Toast.makeText(this@EditProfileActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditProfileActivity, "Update failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                progressBar.visibility = View.GONE
                btnSave.isEnabled = true
                Toast.makeText(this@EditProfileActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun uriToFile(uri: Uri): File? {
        val contentResolver = contentResolver
        val fileName = "profile_temp.jpg"
        val tempFile = File(cacheDir, fileName)
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val outputStream = FileOutputStream(tempFile)
            val buffer = ByteArray(1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            outputStream.flush()
            outputStream.close()
            inputStream.close()
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
