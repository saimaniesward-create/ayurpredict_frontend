package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.simats.medpredict.databinding.ActivityVerifyOtpBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class VerifyOtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerifyOtpBinding

    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerifyOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)


        email = intent.getStringExtra("email")

        // Close icon -> go back
        binding.btnClose.setOnClickListener { finish() }

        // Resend code (You would add a resend OTP API call here)
            binding.tvResend.setOnClickListener {
                if (email != null) {
                    Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show()
                    RetrofitClient.instance.resendOtp(email!!).enqueue(object : retrofit2.Callback<ResendOtpResponse> {
                        override fun onResponse(call: retrofit2.Call<ResendOtpResponse>, response: retrofit2.Response<ResendOtpResponse>) {
                            if (response.isSuccessful && response.body() != null) {
                                val res = response.body()!!
                                Toast.makeText(this@VerifyOtpActivity, res.message, Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this@VerifyOtpActivity, "Failed to send OTP", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<ResendOtpResponse>, t: Throwable) {
                            Toast.makeText(this@VerifyOtpActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
                }
            }

        // Auto-move to next OTP box
        setupOtpTextWatchers()

        // Verify button
        binding.btnVerify.setOnClickListener {
            val otp = binding.otp1.text.toString() +
                      binding.otp2.text.toString() +
                      binding.otp3.text.toString() +
                      binding.otp4.text.toString() +
                      binding.otp5.text.toString() +
                      binding.otp6.text.toString()

            if (email != null && otp.length == 6) {
                performOtpVerification(email!!, otp)
            } else {
                Toast.makeText(this, "Please enter the complete 6-digit code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performOtpVerification(email: String, otp: String) {
        val source = intent.getStringExtra("source")
        
        // Use findViewById to avoid Binding issues
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)
        
        if (source == "reset_password") {
            // Verify Logic for Password Reset
            if (progressBar != null) progressBar.visibility = View.VISIBLE
             Toast.makeText(this, "Verifying...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.verifyResetOtp(email, otp).enqueue(object : retrofit2.Callback<VerifyOtpResponse> {
                override fun onResponse(call: retrofit2.Call<VerifyOtpResponse>, response: retrofit2.Response<VerifyOtpResponse>) {
                     if (progressBar != null) progressBar.visibility = View.GONE
                     if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        // Note: PHP returns "verified"
                        if (res.status == "verified") {
                            Toast.makeText(this@VerifyOtpActivity, "Verified!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@VerifyOtpActivity, ResetPasswordActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@VerifyOtpActivity, res.message, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@VerifyOtpActivity, "Server Error", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: retrofit2.Call<VerifyOtpResponse>, t: Throwable) {
                    if (progressBar != null) progressBar.visibility = View.GONE
                    Toast.makeText(this@VerifyOtpActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
            // Existing Logic for Account Verification (Usually handled by VerifyAccountActivity now, 
            // but keeping this as valid fallback if this activity is reused)
            // ... implementation removed to keep it focused as User said this is for Reset Password ...
             Toast.makeText(this@VerifyOtpActivity, "Invalid Flow", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupOtpTextWatchers() {
        addOtpTextWatcher(binding.otp1, binding.otp2)
        addOtpTextWatcher(binding.otp2, binding.otp3)
        addOtpTextWatcher(binding.otp3, binding.otp4)
        addOtpTextWatcher(binding.otp4, binding.otp5)
        addOtpTextWatcher(binding.otp5, binding.otp6)
    }

    private fun addOtpTextWatcher(current: EditText, next: EditText?) {
        current.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 1) {
                    next?.requestFocus()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }
}
