package com.example.studentbridge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentbridge.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseDatabase.getInstance().reference
    private val firestore = FirebaseFirestore.getInstance()
    private var profileListener: ValueEventListener? = null

    val currentUser  = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val userProfile  = MutableStateFlow<User?>(null)
    val authState    = MutableStateFlow<AuthState>(AuthState.Idle)
    val isInitialLoadComplete = MutableStateFlow(false)
    val isUpdatingProfile = MutableStateFlow(false)

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            currentUser.value = firebaseUser
            
            // Clean up old listener if any
            profileListener?.let { db.child("users").child(currentUser.value?.uid ?: "").removeEventListener(it) }
            
            if (firebaseUser != null) {
                // Presence logic
                val presenceRef = db.child("users").child(firebaseUser.uid).child("isOnline")
                FirebaseDatabase.getInstance().getReference(".info/connected")
                    .addValueEventListener(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            val connected = snapshot.getValue(Boolean::class.java) ?: false
                            if (connected) {
                                presenceRef.setValue(true)
                                presenceRef.onDisconnect().setValue(false)
                            }
                        }
                        override fun onCancelled(error: DatabaseError) {}
                    })

                // FCM Token Refresh
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    db.child("users").child(firebaseUser.uid).child("fcmToken").setValue(token)
                }

                profileListener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            userProfile.value = snapshot.getValue(User::class.java)
                        } else {
                            userProfile.value = null
                        }
                        isInitialLoadComplete.value = true
                        
                        // We only want to auto-reset Loading to Idle if this is a background sync,
                        // not if we're waiting for a Success/Error from a registration/login action.
                        // However, login/register usually handle their own state transitions.
                        if (authState.value is AuthState.Loading && snapshot.exists()) {
                             authState.value = AuthState.Idle
                        }
                    }
                    override fun onCancelled(error: DatabaseError) {
                        authState.value = AuthState.Error("Profile load failed: ${error.message}")
                        isInitialLoadComplete.value = true
                    }
                }
                db.child("users").child(firebaseUser.uid).addValueEventListener(profileListener!!)
            } else {
                userProfile.value = null
                isInitialLoadComplete.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        profileListener?.let { db.child("users").child(currentUser.value?.uid ?: "").removeEventListener(it) }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            authState.value = AuthState.Error("Please fill all fields")
            return
        }
        authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                currentUser.value = it.user
                authState.value = AuthState.Success
            }
            .addOnFailureListener {
                authState.value = AuthState.Error(it.message ?: "Login failed")
            }
    }

    fun register(
        firstName: String, lastName: String,
        email: String, password: String,
        homeCountry: String, destinationCountry: String,
        university: String, city: String
    ) {
        if (listOf(firstName, lastName, email, password, homeCountry, destinationCountry, university, city)
                .any { it.isBlank() }) {
            authState.value = AuthState.Error("Please fill all fields")
            return
        }
        authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid
                saveUserToBothDBs(uid, firstName, lastName, email, homeCountry, destinationCountry, university, city, "")
            }
            .addOnFailureListener {
                authState.value = AuthState.Error(it.message ?: "Registration failed")
            }
    }

    private fun saveUserToBothDBs(
        uid: String, firstName: String, lastName: String, email: String,
        homeCountry: String, destinationCountry: String, university: String,
        city: String, imageUrl: String = ""
    ) {
        val user = User(
            uid = uid,
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            email = email.trim(),
            homeCountry = homeCountry,
            destinationCountry = destinationCountry,
            university = university,
            profileImageUrl = imageUrl,
            city = city.trim(),
            createdAt = System.currentTimeMillis()
        )
        
        // Save to RTDB
        db.child("users").child(uid).setValue(user)
        
        // Save to Firestore
        firestore.collection("users").document(uid).set(user)
            .addOnSuccessListener {
                createDefaultJourneyItemsRTDB(uid)
                authState.value = AuthState.Success
            }
            .addOnFailureListener {
                authState.value = AuthState.Error(it.message ?: "Failed to save profile")
            }
    }

    private fun createDefaultJourneyItemsRTDB(uid: String) {
        val items = listOf(
            JourneyItemData("Student Visa",         "CAS letter verified and visa stamped.",              "Approved",   ""),
            JourneyItemData("Health Insurance",     "IHS surcharge paid and policy active.",              "Active",     ""),
            JourneyItemData("Student Housing",      "Reviewing your contract for Kings Cross Student Living.", "InProgress", "Finish Application"),
            JourneyItemData("Local Bank Account",   "Necessary for local payments and scholarships.",     "Pending",    "Learn More"),
            JourneyItemData("Transport Pass",       "Student Oyster Card ordered.",                       "Done",       ""),
            JourneyItemData("University Registration","Upload your final transcripts to finalize enrollment.", "Pending", "Upload Documents")
        )
        items.forEachIndexed { i, item ->
            val doc = hashMapOf(
                "id" to "$uid-$i", "userId" to uid,
                "title" to item.title, "description" to item.desc,
                "status" to item.status, "actionLabel" to item.action, "order" to i
            )
            db.child("journey").child("$uid-$i").setValue(doc)
        }
    }

    fun logout() {
        auth.signOut()
        currentUser.value = null
        authState.value = AuthState.Idle
    }

    fun resetAuthState() {
        authState.value = AuthState.Idle
    }

    fun updateProfile(
        firstName: String, lastName: String, bio: String,
        university: String, city: String, homeCountry: String, destinationCountry: String,
        onComplete: () -> Unit = {}
    ) {
        val uid = auth.currentUser?.uid ?: return
        isUpdatingProfile.value = true
        authState.value = AuthState.Loading

        val updates = mutableMapOf<String, Any>(
            "firstName" to firstName,
            "lastName" to lastName,
            "bio" to bio,
            "university" to university,
            "city" to city,
            "homeCountry" to homeCountry,
            "destinationCountry" to destinationCountry
        )

        saveUpdatesToBothDBs(uid, updates, onComplete)
    }

    private fun saveUpdatesToBothDBs(uid: String, updates: Map<String, Any>, onComplete: () -> Unit) {
        // Update RTDB
        db.child("users").child(uid).updateChildren(updates)
        
        // Update Firestore
        firestore.collection("users").document(uid).update(updates)
            .addOnSuccessListener {
                authState.value = AuthState.Success
                isUpdatingProfile.value = false
                onComplete()
                viewModelScope.launch {
                    delay(500)
                    if (authState.value is AuthState.Success) {
                        authState.value = AuthState.Idle
                    }
                }
            }
            .addOnFailureListener { e ->
                authState.value = AuthState.Error("Save Error: ${e.localizedMessage}")
                isUpdatingProfile.value = false
            }
    }
}

data class JourneyItemData(val title: String, val desc: String, val status: String, val action: String)

sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val msg: String) : AuthState()
}