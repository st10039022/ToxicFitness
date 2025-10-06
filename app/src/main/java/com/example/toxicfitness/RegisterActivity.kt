package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.toxicfitness.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.registerButton.setOnClickListener {
            val username = binding.registerUsernameEditText.text.toString().trim()
            val password = binding.registerPasswordEditText.text.toString().trim()
            val confirmPassword = binding.ConfirmRegisterPasswordEditText.text.toString().trim()

            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Confirm password does not match", Toast.LENGTH_SHORT).show()
            } else if (!isPasswordValid(password)) {
                Toast.makeText(this, "Password does not meet the required criteria", Toast.LENGTH_LONG).show()
            } else {
                auth.createUserWithEmailAndPassword(username, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            // Save basic profile in Firestore for new user
                            val currentUser = auth.currentUser
                            saveUserToFirestore(currentUser)

                            Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show()
                            // You already sent users to LoginActivity before — keep that flow
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            Log.e("Auth", "Register failed: ${task.exception?.message}")
                        }
                    }
            }
        }

        binding.goToLoginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun isPasswordValid(password: String): Boolean {
        val passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#\$%^&+=!]).{8,}\$"
        return password.matches(Regex(passwordPattern))
    }

    private fun saveUserToFirestore(user: FirebaseUser?) {
        if (user == null) {
            Log.e("Firestore", "saveUserToFirestore: user is null")
            return
        }

        val db = FirebaseFirestore.getInstance()
        val userData = hashMapOf<String, Any>(
            "uid" to user.uid,
            "name" to (user.displayName ?: ""),
            "email" to (user.email ?: ""),
            "photoUrl" to (user.photoUrl?.toString() ?: ""),
            "lastSeen" to System.currentTimeMillis()
        )

        db.collection("users")
            .document(user.uid)
            .set(userData, SetOptions.merge())
            .addOnSuccessListener {
                Log.d("Firestore", "User saved/updated: ${user.uid}")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Failed to save user: ${e.message}")
            }
    }
}
