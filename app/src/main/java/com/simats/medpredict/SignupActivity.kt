package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.simats.medpredict.databinding.ActivitySignupBinding
import okhttp3.ResponseBody

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnSignup.setOnClickListener {
            // Clear previous errors
            binding.etName.error = null
            binding.etPhone.error = null
            binding.etEmail.error = null
            binding.etPassword.error = null
            binding.etConfirmPassword.error = null

            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            if (password != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            performSignup(name, phone, email, password)
        }
    }

    private fun performSignup(name: String, phone: String, email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE

        RetrofitClient.instance.signup(name, email, password, phone)
            .enqueue(object : retrofit2.Callback<ResponseBody> {
                override fun onResponse(
                    call: retrofit2.Call<ResponseBody>,
                    response: retrofit2.Response<ResponseBody>
                ) {
                    binding.progressBar.visibility = View.GONE
                    val rawResponse = response.body()?.string() ?: response.errorBody()?.string() ?: ""
                    Log.d("SignupActivity", "Raw Response: $rawResponse")

                    if (response.isSuccessful && rawResponse.isNotEmpty()) {
                        try {
                            // Manually parse the raw response
                            val signupResponse = Gson().fromJson(rawResponse, SignupResponse::class.java)

                            if (signupResponse.status == "success") {
                                Toast.makeText(this@SignupActivity, signupResponse.message, Toast.LENGTH_LONG).show()

                                if (signupResponse.next == "verify_otp") {
                                    val intent = Intent(this@SignupActivity, VerifyAccountActivity::class.java)
                                    intent.putExtra("email", email)
                                    startActivity(intent)
                                    finish()
                                }
                            } else {
                                // Handle Specific Field Errors
                                when (signupResponse.field) {
                                    "name" -> binding.etName.error = signupResponse.message
                                    "email" -> binding.etEmail.error = signupResponse.message
                                    "password" -> binding.etPassword.error = signupResponse.message
                                    "phone" -> binding.etPhone.error = signupResponse.message
                                    else -> Toast.makeText(this@SignupActivity, "Error: ${signupResponse.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            // This will catch JSON parsing errors or other exceptions
                            Toast.makeText(this@SignupActivity, "Parsing Error: ${e.message}\nResponse: $rawResponse", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        // This handles HTTP errors like 404, 500 etc.
                        Toast.makeText(this@SignupActivity, "Server Error: ${response.code()}\nResponse: $rawResponse", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<ResponseBody>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    // This handles network failures, timeouts etc.
                    Toast.makeText(this@SignupActivity, "Connection Failed: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
