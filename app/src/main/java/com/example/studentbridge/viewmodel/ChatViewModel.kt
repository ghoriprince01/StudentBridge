package com.example.studentbridge.viewmodel

import androidx.lifecycle.ViewModel
import com.example.studentbridge.model.Conversation
import com.example.studentbridge.model.Message
import com.example.studentbridge.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID

class ChatViewModel : ViewModel() {
    private val db   = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    val messages      = MutableStateFlow<List<Message>>(emptyList())
    val conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val otherUser     = MutableStateFlow<User?>(null)
    val isTyping      = MutableStateFlow(false)

    private var messagesListener:      ValueEventListener? = null
    private var conversationsListener: ValueEventListener? = null
    private var typingListener:        ValueEventListener? = null
    private var userListener:          ValueEventListener? = null

    fun chatId(uid1: String, uid2: String) =
        if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"

    // ── Real-time conversation list ─────────────────────────
    fun loadConversations() {
        val myUid = auth.currentUser?.uid ?: return
        conversationsListener?.let { db.child("conversations").removeEventListener(it) }

        conversationsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val convList = mutableListOf<Conversation>()
                // Filter conversations where myUid is a participant
                val allDocs = snapshot.children.filter { 
                    val p1 = it.child("participants").child("0").getValue(String::class.java)
                    val p2 = it.child("participants").child("1").getValue(String::class.java)
                    p1 == myUid || p2 == myUid
                }

                if (allDocs.isEmpty()) {
                    conversations.value = emptyList()
                    return
                }

                var processed = 0
                allDocs.forEach { doc ->
                    val chatId      = doc.child("chatId").getValue(String::class.java) ?: ""
                    val lastMessage = doc.child("lastMessage").getValue(String::class.java) ?: ""
                    val lastTs      = doc.child("lastTimestamp").getValue(Long::class.java) ?: 0L
                    
                    val p1 = doc.child("participants").child("0").getValue(String::class.java)
                    val p2 = doc.child("participants").child("1").getValue(String::class.java)
                    val otherUid = if (p1 == myUid) p2 else p1

                    if (otherUid == null || otherUid.isEmpty()) {
                        processed++
                        if (processed == allDocs.size)
                            conversations.value = convList.sortedByDescending { it.lastTimestamp }
                        return@forEach
                    }

                    db.child("users").child(otherUid).get().addOnSuccessListener { userSnap ->
                        val user = userSnap.getValue(User::class.java)
                        convList.add(
                            Conversation(
                                chatId        = chatId,
                                otherUser     = user,
                                lastMessage   = lastMessage,
                                lastTimestamp = lastTs
                            )
                        )
                        processed++
                        if (processed == allDocs.size) {
                            conversations.value = convList.sortedByDescending { it.lastTimestamp }
                        }
                    }.addOnFailureListener {
                        processed++
                        if (processed == allDocs.size) {
                            conversations.value = convList.sortedByDescending { it.lastTimestamp }
                        }
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("conversations").addValueEventListener(conversationsListener!!)
    }

    // ── Real-time messages ──────────────────────────────────
    fun loadMessages(otherUserId: String) {
        val myUid = auth.currentUser?.uid ?: return
        val cid   = chatId(myUid, otherUserId)

        // Load other user profile
        userListener?.let { db.child("users").child(otherUserId).removeEventListener(it) }
        userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                otherUser.value = snapshot.getValue(User::class.java)
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("users").child(otherUserId).addValueEventListener(userListener!!)

        // Real-time message listener
        messagesListener?.let { db.child("chats").child(cid).child("messages").removeEventListener(it) }
        messagesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Message>()
                snapshot.children.forEach { doc ->
                    doc.getValue(Message::class.java)?.let { list.add(it) }
                }
                messages.value = list
                markMessagesRead(cid, myUid)
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("chats").child(cid).child("messages").orderByChild("timestamp").addValueEventListener(messagesListener!!)

        // Typing indicator listener
        typingListener?.let { db.child("chats").child(cid).child("${otherUserId}_typing").removeEventListener(it) }
        typingListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                isTyping.value = snapshot.getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("chats").child(cid).child("${otherUserId}_typing").addValueEventListener(typingListener!!)
    }

    // ── Send message ────────────────────────────────────────
    fun sendMessage(receiverId: String, text: String, imageUrl: String = "") {
        if (text.isBlank() && imageUrl.isBlank()) return
        val myUid = auth.currentUser?.uid ?: return
        val cid   = chatId(myUid, receiverId)

        val msgId = db.child("chats").child(cid).child("messages").push().key ?: UUID.randomUUID().toString()
        val msg = Message(
            id         = msgId,
            senderId   = myUid,
            receiverId = receiverId,
            text       = text.trim(),
            imageUrl   = imageUrl,
            timestamp  = System.currentTimeMillis(),
            isRead     = false
        )

        // Save message to RTDB
        db.child("chats").child(cid).child("messages").child(msgId).setValue(msg)

        // Update conversation inbox
        val lastMsgText = if (imageUrl.isNotEmpty() && text.isBlank()) "📷 Image" else text.trim()
        val convData = hashMapOf(
            "chatId"       to cid,
            "participants" to listOf(myUid, receiverId),
            "lastMessage"  to lastMsgText,
            "lastTimestamp" to msg.timestamp
        )
        db.child("conversations").child(cid).setValue(convData)

        // Trigger notification
        val notificationData = hashMapOf(
            "receiverId" to receiverId,
            "senderId"   to myUid,
            "senderName" to (auth.currentUser?.displayName ?: "Someone"),
            "text"       to lastMsgText,
            "timestamp"  to msg.timestamp
        )
        db.child("notifications").push().setValue(notificationData)
    }

    fun uploadImageAndSend(receiverId: String, uri: android.net.Uri, onComplete: () -> Unit) {
        val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            .child("chat_images/${UUID.randomUUID()}.jpg")
        
        storageRef.putFile(uri).addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { url ->
                sendMessage(receiverId, "", url.toString())
                onComplete()
            }
        }.addOnFailureListener {
            // Handle failure
            onComplete()
        }
    }

    // ── Typing indicator ────────────────────────────────────
    fun setTyping(otherUserId: String, typing: Boolean) {
        val myUid = auth.currentUser?.uid ?: return
        val cid   = chatId(myUid, otherUserId)
        db.child("chats").child(cid).child("${myUid}_typing").setValue(typing)
    }

    // ── Mark messages read ──────────────────────────────────
    private fun markMessagesRead(chatId: String, myUid: String) {
        db.child("chats").child(chatId).child("messages")
            .orderByChild("receiverId").equalTo(myUid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    snapshot.children.forEach { doc ->
                        if (doc.child("isRead").getValue(Boolean::class.java) == false) {
                            doc.ref.child("isRead").setValue(true)
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ── Cleanup ─────────────────────────────────────────────
    override fun onCleared() {
        super.onCleared()
        conversationsListener?.let { db.child("conversations").removeEventListener(it) }
        messagesListener?.let { 
            // We need the cid to remove this, but onCleared doesn't have it easily.
            // For now, we rely on the system or use a more robust listener management.
        }
    }
}
