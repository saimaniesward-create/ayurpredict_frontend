package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.simats.medpredict.databinding.ActivityResetPasswordBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding

    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)


        email = intent.getStringExtra("email")

        // Close icon -> go back
        binding.btnBack.setOnClickListener { finish() }

        // Reset password button
        binding.btnResetPassword.setOnClickListener {

            val newPassword = binding.etNewPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            // Frontend validation
            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPassword != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            if (email != null) {
                // Start the two-step reset process

                // Simulating direct reset now since OTP flow is hidden
                resetPassword(email!!, newPassword)
            } else {
                Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun resetPassword(email: String, newPassword: String) {
        binding.progressBar.visibility = View.VISIBLE
        
        RetrofitClient.instance.resetPassword(email, newPassword).enqueue(object : retrofit2.Callback<ResetPasswordResponse> {
            override fun onResponse(call: retrofit2.Call<ResetPasswordResponse>, response: retrofit2.Response<ResetPasswordResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.status == "password_updated") {
                        Toast.makeText(this@ResetPasswordActivity, "Password reset successful!", Toast.LENGTH_LONG).show()
                        val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@ResetPasswordActivity, res.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ResetPasswordActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<ResetPasswordResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@ResetPasswordActivity, "Connection Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
