package com.example.studentbridge.viewmodel

import androidx.lifecycle.ViewModel
import com.example.studentbridge.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow

class SearchViewModel : ViewModel() {
    private val db   = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    val results   = MutableStateFlow<List<User>>(emptyList())
    private var allUsers = emptyList<User>()
    val isLoading = MutableStateFlow(false)
    val filter    = MutableStateFlow("All")
    val countries = MutableStateFlow<List<String>>(emptyList())
    val followingIds = MutableStateFlow<Set<String>>(emptySet())
    private var lastQuery = ""

    init { 
        observeUsers()
        loadFollowing()
    }

    private fun observeUsers() {
        isLoading.value = true
        db.child("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val myUid = auth.currentUser?.uid
                val users = snapshot.children.mapNotNull { doc ->
                    val user = doc.getValue(User::class.java)?.copy(uid = doc.key ?: "")
                    // Only include user if they have a firstName (basic check for valid profile)
                    if (user?.firstName?.isNotEmpty() == true) user else null
                }.filter { it.uid != myUid }
                
                allUsers = users
                
                // Re-apply filter and sort countries
                val uniqueCountries = allUsers.map { it.homeCountry }.filter { it.isNotEmpty() }.distinct().sorted()
                countries.value = listOf("All") + uniqueCountries

                if (lastQuery.isBlank()) {
                    applyFilter()
                } else {
                    search(lastQuery)
                }
                isLoading.value = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading.value = false
            }
        })
    }

    private fun loadFollowing() {
        val myUid = auth.currentUser?.uid ?: return
        db.child("follows").orderByChild("followerId").equalTo(myUid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val ids = snapshot.children.mapNotNull { it.child("followingId").value as? String }.toSet()
                    followingIds.value = ids
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun toggleFollow(otherUserId: String) {
        val myUid = auth.currentUser?.uid ?: return
        val isFollowing = followingIds.value.contains(otherUserId)
        
        if (isFollowing) {
            // Unfollow
            db.child("follows").orderByChild("followerId").equalTo(myUid).get().addOnSuccessListener { snapshot ->
                snapshot.children.forEach { child ->
                    if (child.child("followingId").value == otherUserId) {
                        child.ref.removeValue()
                    }
                }
            }
        } else {
            // Follow
            val followData = hashMapOf(
                "followerId" to myUid,
                "followingId" to otherUserId,
                "timestamp" to System.currentTimeMillis()
            )
            db.child("follows").push().setValue(followData)
        }
    }

    fun search(query: String) {
        lastQuery = query
        if (query.isBlank()) { 
            applyFilter()
            return 
        }
        val q = query.lowercase()
        results.value = allUsers.filter {
            (it.firstName.lowercase().contains(q) ||
                    it.lastName.lowercase().contains(q) ||
                    it.city.lowercase().contains(q) ||
                    it.university.lowercase().contains(q) ||
                    it.homeCountry.lowercase().contains(q))
        }.let { filtered ->
            if (filter.value == "All") filtered
            else filtered.filter { it.homeCountry == filter.value }
        }
    }

    fun setFilter(newFilter: String) {
        filter.value = newFilter
        applyFilter()
    }

    private fun applyFilter() {
        if (filter.value == "All") {
            results.value = allUsers
        } else {
            results.value = allUsers.filter { it.homeCountry == filter.value }
        }
    }
}
