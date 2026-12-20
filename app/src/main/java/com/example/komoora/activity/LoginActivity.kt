package com.example.komoora.activity

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.komoora.data.api.AuthCredentials
import com.example.komoora.data.api.RetrofitClient
import com.example.komoora.data.api.SignUpCredentials
import com.example.komoora.databinding.ActivityLoginPageBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {
    companion object {
        const val AUTH_REDIRECT_URI = "komoora://auth/callback"
    }

    private lateinit var binding: ActivityLoginPageBinding
    private val prefs by lazy { getSharedPreferences("user_pref", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleAuthRedirect(intent)
        binding.btnLogin.setOnClickListener { login() }
        binding.tvSignUp.setOnClickListener { showSignUpDialog() }
        binding.layoutSignUp.setOnClickListener { showSignUpDialog() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthRedirect(intent)
    }

    private fun handleAuthRedirect(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "komoora" && uri.host == "auth" && uri.path == "/callback") {
            Toast.makeText(
                this,
                "Tautan konfirmasi diterima. Jika email sudah terverifikasi, silakan login.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun login() {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Masukkan email yang valid"
            return
        }
        if (password.length < 6) {
            binding.etPassword.error = "Password minimal 6 karakter"
            return
        }
        setLoading(true)
        lifecycleScope.launch {
            try {
                val result = RetrofitClient.authService.signIn(
                    RetrofitClient.API_KEY,
                    credentials = AuthCredentials(email, password)
                )
                val token = result.accessToken
                if (token.isNullOrBlank()) {
                    Toast.makeText(this@LoginActivity,
                        result.message ?: result.msg ?: "Login gagal. Periksa email dan password.",
                        Toast.LENGTH_LONG).show()
                } else {
                    val name = result.user?.user_metadata?.get("full_name")
                        ?: result.user?.email?.substringBefore("@")
                        ?: email.substringBefore("@")
                    prefs.edit()
                        .putBoolean("isLogin", true)
                        .putString("username", email)
                        .putString("email", email)
                        .putString("name", name)
                        .putString("access_token", token)
                        .apply()
                    openHome()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = (e as? HttpException)?.response()?.errorBody()?.string()
                android.util.Log.e("KomooraAuth", "Login gagal: ${detail ?: e.message}", e)
                Toast.makeText(
                    this@LoginActivity,
                    authErrorMessage(detail, "Login gagal. Periksa email, password, dan konfigurasi Supabase."),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun showSignUpDialog() {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(26).toFloat()
                setColor(Color.WHITE)
                setStroke(dp(1), Color.rgb(214, 230, 247))
            }
        }
        val title = android.widget.TextView(this).apply {
            text = "Buat akun Komoora"
            textSize = 21f
            setTextColor(Color.rgb(13, 58, 132))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val subtitle = android.widget.TextView(this).apply {
            text = "Daftar untuk menyimpan destinasi favorit dan merencanakan perjalanan di NTT."
            textSize = 13f
            setTextColor(Color.rgb(83, 101, 121))
            setPadding(0, dp(7), 0, dp(16))
        }
        fun field(hintText: String, inputType: Int): EditText =
            EditText(this).apply {
                hint = hintText
                this.inputType = inputType
                textSize = 15f
                setTextColor(Color.rgb(13, 58, 132))
                setHintTextColor(Color.rgb(105, 126, 148))
                background = GradientDrawable().apply {
                    cornerRadius = dp(15).toFloat()
                    setColor(Color.rgb(238, 246, 253))
                    setStroke(dp(1), Color.rgb(220, 234, 247))
                }
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
                ).apply { bottomMargin = dp(10) }
            }
        val nameInput = field(
            "Nama lengkap",
            android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS
        )
        val emailInput = field(
            "Alamat email",
            android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val passwordInput = field(
            "Password (minimal 8 karakter)",
            android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        card.addView(title)
        card.addView(subtitle)
        card.addView(nameInput)
        card.addView(emailInput)
        card.addView(passwordInput)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.END or android.view.Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        val cancel = android.widget.Button(this).apply {
            text = "Batal"
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.rgb(13, 58, 132))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.rgb(232, 242, 251))
            }
            layoutParams = LinearLayout.LayoutParams(dp(104), dp(48)).apply {
                marginEnd = dp(10)
            }
        }
        val create = android.widget.Button(this).apply {
            text = "Buat akun"
            isAllCaps = false
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.rgb(13, 58, 132))
            }
            layoutParams = LinearLayout.LayoutParams(dp(126), dp(48))
        }
        actions.addView(cancel)
        actions.addView(create)
        card.addView(actions)

        val dialog = AlertDialog.Builder(this).setView(card).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        cancel.setOnClickListener { dialog.dismiss() }
        create.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            when {
                name.length < 2 -> nameInput.error = "Masukkan nama lengkap"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    emailInput.error = "Email tidak valid"
                password.length < 8 -> passwordInput.error = "Gunakan minimal 8 karakter"
                else -> {
                    dialog.dismiss()
                    register(name, email, password)
                }
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun register(name: String, email: String, password: String) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val result = RetrofitClient.authService.signUp(
                    RetrofitClient.API_KEY,
                    SignUpCredentials(email, password, mapOf("full_name" to name)),
                    redirectTo = AUTH_REDIRECT_URI
                )
                if (result.accessToken.isNullOrBlank()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Pendaftaran dikirim. Jika verifikasi email diaktifkan, buka email untuk mengonfirmasi akun, lalu login.",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.etEmail.setText(email)
                    binding.etPassword.text?.clear()
                } else {
                    Toast.makeText(this@LoginActivity, "Akun berhasil dibuat. Silakan login.", Toast.LENGTH_LONG).show()
                    binding.etEmail.setText(email)
                    binding.etPassword.text?.clear()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = (e as? HttpException)?.response()?.errorBody()?.string()
                android.util.Log.e("KomooraAuth", "Registrasi gagal: ${detail ?: e.message}", e)
                Toast.makeText(
                    this@LoginActivity,
                    authErrorMessage(detail, "Pendaftaran gagal. Periksa koneksi atau pengaturan Supabase Auth."),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun authErrorMessage(raw: String?, fallback: String): String {
        val message = raw.orEmpty().lowercase()
        return when {
            "invalid login credentials" in message -> "Email atau password salah."
            "email not confirmed" in message -> "Email belum dikonfirmasi. Periksa kotak masuk email."
            "user already registered" in message -> "Email sudah terdaftar. Silakan login."
            "password should be at least" in message -> "Password belum memenuhi ketentuan."
            "signup is disabled" in message -> "Pendaftaran akun sedang dinonaktifkan di Supabase."
            "email rate limit exceeded" in message -> "Terlalu banyak percobaan. Coba beberapa saat lagi."
            else -> fallback
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = if (loading) "Memproses..." else "Login"
    }

    private fun openHome() {
        startActivity(Intent(this, BaseActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
