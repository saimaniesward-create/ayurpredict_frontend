package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.simats.medpredict.databinding.ActivitySignupBinding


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

            // Frontend validation
            if (password != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Call the signup method
            performSignup(name, phone, email, password)
        }
    }

    private fun performSignup(name: String, phone: String, email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE

        // Use ApiService from the separate file via RetrofitClient.instance
        RetrofitClient.instance.signup(name, email, password, phone)
            .enqueue(object : retrofit2.Callback<SignupResponse> {
                override fun onResponse(
                    call: retrofit2.Call<SignupResponse>,
                    response: retrofit2.Response<SignupResponse>
                ) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val signupResponse = response.body()!!
                        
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
                                else -> Toast.makeText(this@SignupActivity, signupResponse.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(this@SignupActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<SignupResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@SignupActivity, "Connection Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
