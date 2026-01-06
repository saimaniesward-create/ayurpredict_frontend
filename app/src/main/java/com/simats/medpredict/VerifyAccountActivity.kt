package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerifyAccountActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_account)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val etOtp1 = findViewById<EditText>(R.id.etOtp1)
        val etOtp2 = findViewById<EditText>(R.id.etOtp2)
        val etOtp3 = findViewById<EditText>(R.id.etOtp3)
        val etOtp4 = findViewById<EditText>(R.id.etOtp4)
        val etOtp5 = findViewById<EditText>(R.id.etOtp5)
        val etOtp6 = findViewById<EditText>(R.id.etOtp6)
        val tvResendCode = findViewById<TextView>(R.id.tvResendCode)
        val btnVerify = findViewById<Button>(R.id.btnVerify)

        // Back button
        btnBack.setOnClickListener { finish() }

        // Resend code
        tvResendCode.setOnClickListener {
            val email = intent.getStringExtra("email")
            if (email != null) {
                Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show()
                RetrofitClient.instance.resendOtp(email).enqueue(object : retrofit2.Callback<ResendOtpResponse> {
                    override fun onResponse(call: retrofit2.Call<ResendOtpResponse>, response: retrofit2.Response<ResendOtpResponse>) {
                        if (response.isSuccessful && response.body() != null) {
                            val res = response.body()!!
                            Toast.makeText(this@VerifyAccountActivity, res.message, Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@VerifyAccountActivity, "Failed to send OTP", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<ResendOtpResponse>, t: Throwable) {
                        Toast.makeText(this@VerifyAccountActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show()
            }
        }

        // Auto-move to next OTP box
        addOtpTextWatcher(etOtp1, etOtp2)
        addOtpTextWatcher(etOtp2, etOtp3)
        addOtpTextWatcher(etOtp3, etOtp4)
        addOtpTextWatcher(etOtp4, etOtp5)
        addOtpTextWatcher(etOtp5, etOtp6)

        // Verify button
        btnVerify.setOnClickListener {
            val otp = "${etOtp1.text}${etOtp2.text}${etOtp3.text}${etOtp4.text}${etOtp5.text}${etOtp6.text}"
            val email = intent.getStringExtra("email")

            if (email != null && otp.length == 6) {
                Toast.makeText(this, "Verifying...", Toast.LENGTH_SHORT).show()
                RetrofitClient.instance.verifyOtp(email, otp).enqueue(object : Callback<VerifyOtpResponse> {
                    override fun onResponse(call: Call<VerifyOtpResponse>, response: Response<VerifyOtpResponse>) {
                        if (response.isSuccessful && response.body() != null) {
                            val res = response.body()!!
                            if (res.status == "verified") {
                                Toast.makeText(this@VerifyAccountActivity, "Account verified!", Toast.LENGTH_SHORT).show()
                                
                                val intent = Intent(this@VerifyAccountActivity, LoginActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(this@VerifyAccountActivity, res.message, Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this@VerifyAccountActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                        Toast.makeText(this@VerifyAccountActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Please enter the complete 6-digit code or check email", Toast.LENGTH_SHORT).show()
            }
        }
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
