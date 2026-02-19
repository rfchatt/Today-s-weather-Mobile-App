package com.example.api_practice2

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.delay
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private lateinit var edt_name: EditText
    private lateinit var edt_email: EditText
    private lateinit var edt_password: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edt_name = findViewById(R.id.edt_name)
        edt_email = findViewById(R.id.edt_email)
        edt_password = findViewById(R.id.edt_password)
        val btn_continue = findViewById<MaterialButton>(R.id.btn_continue)
        val btn_goole = findViewById<MaterialButton>(R.id.btn_google)
        var txt_continue_without_account = findViewById<TextView>(R.id.txt_continue_without_account)

        btn_continue.setOnClickListener {
            val name = edt_name.text.toString()
            val email = edt_email.text.toString()
            val password = edt_password.text.toString()

            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                toNextActivity(name, email)
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        // On demande juste le profil de base pour tester
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        btn_goole.setOnClickListener {
            Toast.makeText(this, "Authentification..", Toast.LENGTH_LONG).show()
             signInLauncher.launch(mGoogleSignInClient.signInIntent)
        }

        txt_continue_without_account.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
        }

    }

    // Le launcher qui gère le retour de la fenêtre Google
    private val signInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

        try {
            val account: GoogleSignInAccount = task.getResult(ApiException::class.java)

            var name = account.displayName.toString()
            var email = account.email.toString()

            Toast.makeText(this, "Login with Google Seccessful.", Toast.LENGTH_SHORT).show()

            toNextActivity(name, email)

        } catch (e: ApiException) {
            Toast.makeText(this, "Error code : ${e.statusCode}", Toast.LENGTH_SHORT).show()
        }

    }

    private fun toNextActivity(name: String, email: String) {
        val intent = Intent(this, MainActivity2::class.java)
        val bundle = Bundle()
        bundle.putString("NAME", name)
        bundle.putString("EMAIL", email)
        intent.putExtras(bundle)
        startActivity(intent)
    }

}

