package com.example.studentbridge.viewmodel

import androidx.lifecycle.ViewModel
import com.example.studentbridge.model.Post
import com.example.studentbridge.model.User
import com.example.studentbridge.model.Event
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance().reference
    private val auth    = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    val posts           = MutableStateFlow<List<Post>>(emptyList())
    val nearbyStudents   = MutableStateFlow<List<User>>(emptyList())
    val upcomingEvents   = MutableStateFlow<List<Event>>(emptyList())
    val currentUserData  = MutableStateFlow<User?>(null)
    val selectedCategory = MutableStateFlow("All Posts")
    
    private val _isUploading = MutableStateFlow(false)
    val isUploading = _isUploading.asStateFlow()

    private val _postSuccess = MutableStateFlow(false)
    val postSuccess = _postSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _selectedDestination = MutableStateFlow("")
    val selectedDestination = _selectedDestination.asStateFlow()

    private val _checklist = MutableStateFlow<List<ChecklistItem>>(emptyList())
    val checklist = _checklist.asStateFlow()

    init {
        loadCurrentUser()
        loadPosts()
        loadNearbyStudents()
        loadEvents()
        addDemoUsersIfNeeded()
    }

    private fun addDemoUsersIfNeeded() {
        val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance().reference
        rtdb.child("users").get().addOnSuccessListener { snapshot ->
            // If there are very few users (e.g. only 1 or 2), add demo users
            if (snapshot.childrenCount <= 2) {
                val demoUsers = listOf(
                    User(
                        uid = "demo_user_1",
                        firstName = "Emma",
                        lastName = "Wilson",
                        email = "emma.wilson@demo.com",
                        homeCountry = "Canada",
                        destinationCountry = "United Kingdom",
                        university = "University of Oxford",
                        city = "Oxford",
                        bio = "International relations student from Canada.",
                        profileImageUrl = "https://i.pravatar.cc/150?u=demo1"
                    ),
                    User(
                        uid = "demo_user_2",
                        firstName = "Liam",
                        lastName = "Chen",
                        email = "liam.chen@demo.com",
                        homeCountry = "China",
                        destinationCountry = "USA",
                        university = "Stanford University",
                        city = "Palo Alto",
                        bio = "Aspiring software engineer.",
                        profileImageUrl = "https://i.pravatar.cc/150?u=demo2"
                    ),
                    User(
                        uid = "demo_user_3",
                        firstName = "Sofia",
                        lastName = "Garcia",
                        email = "sofia.garcia@demo.com",
                        homeCountry = "Spain",
                        destinationCountry = "France",
                        university = "Sorbonne University",
                        city = "Paris",
                        bio = "Art history lover and foodie.",
                        profileImageUrl = "https://i.pravatar.cc/150?u=demo3"
                    )
                )

                demoUsers.forEach { user ->
                    rtdb.child("users").child(user.uid).setValue(user)
                }
            }
        }
    }

    private fun loadCurrentUser() {
        val uid = auth.currentUser?.uid ?: return
        rtdb.child("users").child(uid).addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                snapshot.getValue(User::class.java)?.let { 
                    currentUserData.value = it 
                    if (_selectedDestination.value.isEmpty()) {
                        _selectedDestination.value = it.destinationCountry
                    }
                    updateChecklist(_selectedDestination.value)
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
    }

    fun setDestination(country: String) {
        _selectedDestination.value = country
        updateChecklist(country)
        loadNearbyStudents()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun updateChecklist(country: String) {
        val universalItems = listOf(
            ChecklistItem("passport", "Passport", "Ready", "Success", "Ensure your passport is valid for at least 6 months beyond your stay."),
            ChecklistItem("travel_docs", "Travel Documents", "Ready", "Success", "Keep digital and physical copies of all your important documents."),
            ChecklistItem("packing", "Packing", "In Progress", "Warning", "Make a checklist of essentials and check airline baggage limits.")
        )

        val specificItems = when (country) {
            "United Kingdom", "UK" -> listOf(
                ChecklistItem("visa_cas", "Visa (CAS)", "Required", "Error", "Your Confirmation of Acceptance for Studies (CAS) is essential for your Student Visa application."),
                ChecklistItem("nhs_fee", "NHS Health Surcharge", "Paid", "Success", "Paying the Immigration Health Surcharge (IHS) gives you access to the UK's National Health Service."),
                ChecklistItem("tb_test", "TB Test", "Required", "Error", "Depending on your home country, you might need a tuberculosis (TB) test for your visa."),
                ChecklistItem("brp_pickup", "BRP Collection", "Pending", "Warning", "Your Biometric Residence Permit (BRP) is your proof of right to stay in the UK."),
                ChecklistItem("accommodation", "Accommodation", "In Progress", "Warning", "Secure your student housing or private rental before you arrive."),
                ChecklistItem("bank_uk", "UK Bank Account", "Not Started", "Warning", "Open a student bank account with banks like HSBC, Barclays, or digital ones like Monzo."),
                ChecklistItem("sim_card", "UK SIM Card", "Ready", "Success", "Get a local SIM card (giffgaff, EE, Vodafone) for cheap data and calls.")
            )
            "United States", "USA" -> listOf(
                ChecklistItem("f1_visa", "F1 Visa", "Required", "Error", "The F1 visa is for international students attending academic programs in the US."),
                ChecklistItem("sevis_fee", "SEVIS Fee", "Paid", "Success", "The I-901 SEVIS Fee is required for all F and M students."),
                ChecklistItem("health_insurance_us", "Health Insurance", "Not Started", "Warning", "Medical care in the US is expensive; ensure you have comprehensive student insurance."),
                ChecklistItem("i20_form", "I-20 Form", "Ready", "Success", "The I-20 is a multi-purpose document issued by your US university."),
                ChecklistItem("housing_us", "Housing Selection", "In Progress", "Warning", "Research on-campus vs off-campus housing options early."),
                ChecklistItem("bank_account_us", "Bank Account", "Ready", "Success", "Opening a US bank account helps manage your tuition and living expenses.")
            )
            "Canada" -> listOf(
                ChecklistItem("study_permit", "Study Permit", "In Progress", "Warning", "Most international students need a study permit to study in Canada."),
                ChecklistItem("gic_account", "GIC Account", "Ready", "Success", "A Guaranteed Investment Certificate (GIC) is often required for the Student Direct Stream (SDS)."),
                ChecklistItem("caq_quebec", "CAQ (Quebec)", "N/A", "Success", "If studying in Quebec, you must obtain a Certificat d'acceptation du Québec."),
                ChecklistItem("housing_ca", "Housing", "Required", "Error", "Canada has a competitive housing market; start your search early."),
                ChecklistItem("winter_clothing", "Winter Clothing", "Not Started", "Warning", "Canadian winters are harsh; invest in good quality thermal wear and jackets.")
            )
            "Australia" -> listOf(
                ChecklistItem("subclass_500", "Student Visa (500)", "Required", "Error", "The Subclass 500 visa allows you to stay in Australia for up to 5 years."),
                ChecklistItem("oshc_health", "OSHC Health Cover", "Paid", "Success", "Overseas Student Health Cover (OSHC) is mandatory for international students."),
                ChecklistItem("coe_doc", "Confirmation of Enrolment", "Ready", "Success", "Your CoE is issued by your university after you accept your offer."),
                ChecklistItem("housing_au", "Accommodation", "In Progress", "Warning", "Consider purpose-built student accommodation (PBSA) or private rentals."),
                ChecklistItem("tfn_tax", "Tax File Number (TFN)", "Not Started", "Warning", "You need a TFN to work and pay tax in Australia."),
                ChecklistItem("bank_au", "Australian Bank Account", "Pending", "Warning", "Many Australian banks allow you to open an account online before you arrive.")
            )
            "Germany" -> listOf(
                ChecklistItem("visa_de", "Student Visa", "Required", "Error", "Non-EU students usually require a visa to study in Germany."),
                ChecklistItem("blocked_account", "Blocked Account", "Ready", "Success", "A Sperrkonto (Blocked Account) is needed to prove financial means."),
                ChecklistItem("health_insurance_de", "Health Insurance", "In Progress", "Warning", "Proof of health insurance is required for enrollment and visa."),
                ChecklistItem("accommodation_de", "Housing", "Required", "Error", "Student dorms (Studentenwerk) are affordable but have long waiting lists."),
                ChecklistItem("enrollment_de", "University Enrollment", "Pending", "Warning", "Formally register at your university after arriving in Germany."),
                ChecklistItem("city_registration", "City Registration", "Not Started", "Warning", "Register your address at the local citizens' office (Bürgeramt) within 2 weeks.")
            )
            "France" -> listOf(
                ChecklistItem("visa_validation", "Visa Validation (VLS-TS)", "Required", "Error", "Within 3 months of arrival, you must validate your VLS-TS visa online. The fee is €50 (tax stamp).", "https://administration-etrangers-en-france.interieur.gouv.fr"),
                ChecklistItem("social_security", "Health Insurance (CPAM)", "Required", "Error", "Registration for French social security is mandatory and free. Register at etudiant-etranger.ameli.fr after arriving and enrolling.", "https://etudiant-etranger.ameli.fr"),
                ChecklistItem("cvec_fee", "CVEC Payment", "Paid", "Success", "The Student and Campus Life Contribution (CVEC) is an annual fee (€100) to improve student life.", "https://cvec.etudiant.gouv.fr"),
                ChecklistItem("caf_housing", "Housing Subsidy (CAF)", "Not Started", "Warning", "You may be eligible for APL housing assistance from the CAF to reduce your rent cost.", "https://www.caf.fr"),
                ChecklistItem("bank_fr", "French Bank Account", "In Progress", "Warning", "Needed for CAF and CPAM reimbursements. Many banks like BNP, SG or online ones like Revolut/Lydia work.")
            )
            else -> listOf(
                ChecklistItem("local_currency", "Local Currency", "Not Started", "Warning", "Carry some cash in the local currency for immediate expenses.")
            )
        }
        _checklist.value = universalItems + specificItems
    }

    fun loadPosts(category: String = "All Posts") {
        selectedCategory.value = category
        var query: Query = firestore.collection("posts").orderBy("timestamp", Query.Direction.DESCENDING)
        if (category != "All Posts") query = query.whereEqualTo("category", category)
        query.addSnapshotListener { snap, _ ->
            snap?.let { posts.value = it.toObjects(Post::class.java) }
        }
    }

    fun loadNearbyStudents() {
        val dest = selectedDestination.value
        rtdb.child("users").get().addOnSuccessListener { snapshot ->
            val allUsers = snapshot.children.mapNotNull { doc ->
                doc.getValue(User::class.java)?.copy(uid = doc.key ?: "")
            }.filter { it.uid != auth.currentUser?.uid }

            val filtered = allUsers.filter { it.destinationCountry == dest }
            
            if (filtered.isEmpty()) {
                nearbyStudents.value = allUsers.take(10)
            } else {
                nearbyStudents.value = filtered.take(10)
            }
        }
    }

    private fun loadEvents() {
        firestore.collection("events").orderBy("date").limit(5)
            .addSnapshotListener { snap, _ ->
                snap?.let { upcomingEvents.value = it.toObjects(Event::class.java) }
            }
    }

    fun createPost(content: String, category: String, imageUri: Uri? = null) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _errorMessage.value = "You must be logged in to post."
            return
        }
        
        val uid = currentUser.uid
        val user = currentUserData.value ?: User(uid = uid, firstName = "Student")
        
        viewModelScope.launch {
            _errorMessage.value = null
            _isUploading.value = true
            _postSuccess.value = false
            
            try {
                var imageUrl = ""
                if (imageUri != null) {
                    val fileName = "post_${System.currentTimeMillis()}.jpg"
                    val ref = storage.reference.child("posts").child(fileName)
                    ref.putFile(imageUri).await()
                    imageUrl = ref.downloadUrl.await().toString()
                }
                
                val authorName = if (user.firstName.isEmpty() && user.lastName.isEmpty()) "Student" 
                                 else "${user.firstName} ${user.lastName}".trim()
                
                val post = Post(
                    id = UUID.randomUUID().toString(),
                    authorId = uid,
                    authorName = authorName,
                    authorImageUrl = "",
                    authorUniversity = user.university,
                    content = content,
                    imageUrl = imageUrl,
                    category = category,
                    likedBy = emptyList(),
                    timestamp = System.currentTimeMillis()
                )
                
                firestore.collection("posts").document(post.id).set(post)
                
                // We don't strictly .await() the firestore set() here because it might hang 
                // if the connection is poor or the Firestore API is not yet enabled, 
                // even though the data is saved locally by Firestore's persistence.
                _errorMessage.value = null
                _postSuccess.value = true // Success! (Optimistic update)
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun resetPostSuccess() {
        _postSuccess.value = false
    }

    fun toggleLike(post: Post) {
        val uid = auth.currentUser?.uid ?: return
        val isLiked = post.likedBy.contains(uid)
        
        val newLikedBy = if (isLiked) {
            post.likedBy - uid
        } else {
            post.likedBy + uid
        }
        
        firestore.collection("posts").document(post.id).update(
            "likedBy", newLikedBy,
            "likes", newLikedBy.size
        )
    }
}

data class ChecklistItem(
    val id: String,
    val title: String, 
    val status: String, 
    val state: String,
    val description: String = "",
    val websiteUrl: String = ""
) // state: "Success", "Warning", "Error"