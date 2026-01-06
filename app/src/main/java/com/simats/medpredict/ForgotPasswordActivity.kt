package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.simats.medpredict.databinding.ActivityForgotPasswordBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)



        // Back arrow -> go back
        binding.btnBack.setOnClickListener { finish() }

        // Back to login text
        binding.tvBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Send OTP button
        binding.btnSendOtp.setOnClickListener {
            binding.etEmail.error = null
            val email = binding.etEmail.text.toString().trim()

            if (email.isEmpty()) {
                binding.etEmail.error = "Email required"
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmail.error = "Invalid email format"
                return@setOnClickListener
            }

            sendOtp(email)
        }
    }

    private fun sendOtp(email: String) {
        binding.progressBar.visibility = View.VISIBLE

        RetrofitClient.instance.forgotPassword(email).enqueue(object : retrofit2.Callback<ForgotPasswordResponse> {
            override fun onResponse(call: retrofit2.Call<ForgotPasswordResponse>, response: retrofit2.Response<ForgotPasswordResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "otp_sent") {
                        Toast.makeText(this@ForgotPasswordActivity, res.message, Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@ForgotPasswordActivity, VerifyOtpActivity::class.java)
                        intent.putExtra("email", email)
                        intent.putExtra("source", "reset_password")
                        startActivity(intent)
                    } else {
                        binding.etEmail.error = res.message
                    }
                } else {
                    Toast.makeText(this@ForgotPasswordActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<ForgotPasswordResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@ForgotPasswordActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
