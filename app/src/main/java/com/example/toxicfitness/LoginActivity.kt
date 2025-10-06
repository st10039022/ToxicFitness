package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.toxicfitness.databinding.ActivityLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    private val signInLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.result
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: Exception) {
                Toast.makeText(this, "Google sign-in failed", Toast.LENGTH_SHORT).show()
                Log.e("Auth", "Google sign-in error: ${e.message}")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Email/Password login
        binding.loginButton.setOnClickListener {
            val username = binding.loginUsernameEditText.text.toString().trim()
            val password = binding.loginPasswordEditText.text.toString().trim()
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
            } else {
                auth.signInWithEmailAndPassword(username, password).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Save user to Firestore (ensures users/{uid} exists)
                        val currentUser = auth.currentUser
                        saveUserToFirestore(currentUser)

                        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        Log.e("Auth", "Email sign-in failed: ${task.exception?.message}")
                    }
                }
            }
        }

        // Password reset
        binding.btnforgotPassword.setOnClickListener {
            val email = binding.loginUsernameEditText.text.toString().trim()
            if (email.isNotEmpty()) {
                auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Reset link sent to your email", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Failed to send reset email: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Enter your email to reset password", Toast.LENGTH_SHORT).show()
            }
        }

        // Navigate to register
        binding.goToRegisterButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Google sign in setup
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        binding.btnGoogleSignIn.setOnClickListener {
            signInLauncher.launch(googleSignInClient.signInIntent)
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // After Firebase auth, show biometric prompt (you already have BiometricUtil)
                BiometricUtil.showBiometricPrompt(
                    this,
                    onSuccess = {
                        // User passed biometric — persist basic profile to Firestore and continue
                        val currentUser = auth.currentUser
                        saveUserToFirestore(currentUser)
                        Toast.makeText(this, "Google login successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    onFailure = { msg ->
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        // sign out if biometric fails
                        auth.signOut()
                        googleSignInClient.signOut()
                    }
                )
            } else {
                Toast.makeText(this, "Firebase authentication failed", Toast.LENGTH_SHORT).show()
                Log.e("Auth", "Google Firebase auth failed: ${task.exception?.message}")
            }
        }
    }

    // Save basic user profile document under users/{uid}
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
