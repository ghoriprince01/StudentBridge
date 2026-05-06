package com.example.studentbridge.viewmodel

import androidx.lifecycle.ViewModel
import com.example.studentbridge.model.JourneyItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow

class JourneyViewModel : ViewModel() {
    private val db   = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    val journeyItems = MutableStateFlow<List<JourneyItem>>(emptyList())
    val progress     = MutableStateFlow(0f)

    private var journeyListener: ValueEventListener? = null

    init { loadJourney() }

    private fun loadJourney() {
        val uid = auth.currentUser?.uid ?: return
        
        journeyListener?.let { db.child("journey").removeEventListener(it) }
        
        journeyListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = mutableListOf<JourneyItem>()
                snapshot.children.forEach { doc ->
                    val item = doc.getValue(JourneyItem::class.java)
                    if (item?.userId == uid) {
                        items.add(item)
                    }
                }
                
                val sortedItems = items.sortedBy { it.order }
                journeyItems.value = sortedItems
                
                val done = sortedItems.count { it.status in listOf("Done", "Approved", "Active") }
                progress.value = if (sortedItems.isEmpty()) 0f else done.toFloat() / sortedItems.size
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        
        // Since we don't have a complex query index yet, we filter in code or use orderBy
        db.child("journey").orderByChild("userId").equalTo(uid).addValueEventListener(journeyListener!!)
    }

    fun updateStatus(itemId: String, newStatus: String) {
        db.child("journey").child(itemId).child("status").setValue(newStatus)
    }

    override fun onCleared() {
        super.onCleared()
        journeyListener?.let { db.child("journey").removeEventListener(it) }
    }
}
