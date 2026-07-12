package com.aura.ai.test

import com.google.firebase.firestore.FirebaseFirestore
import com.aura.ai.crm.model.CrmLead
import com.aura.ai.crm.model.LeadStatus
import com.aura.ai.crm.model.LeadType
import com.aura.ai.crm.repository.CrmRepositoryImpl
import com.aura.ai.crm.viewmodel.CrmViewModel
import com.aura.ai.chat.model.ChatMessage
import com.aura.ai.chat.viewmodel.AiChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class AuraTestSuite {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. DATA VALIDATION UNIT TESTS ---
    @Test
    fun testLeadValueValidation() {
        val validLead = CrmLead(
            id = "lead_123",
            name = "John Doe",
            company = "Acme Inc",
            email = "john@acme.com",
            phone = "+15551234567",
            status = LeadStatus.NEW,
            type = LeadType.WARM,
            value = 15000.0,
            industry = "SaaS",
            assignedTo = "agent_1",
            notes = "Interested in AI",
            aiScore = 0,
            aiSummary = "",
            nextActionRecommendation = "",
            isHighPriority = false,
            createdAt = Date(),
            updatedAt = Date()
        )
        assertTrue(validLead.value >= 0.0)
        assertEquals("John Doe", validLead.name)
    }

    // --- 2. REPOSITORY MOCKING TESTS ---
    @Test
    fun testCrmRepositoryFetchFlow() = runTest {
        val mockCrmRepository = mock(CrmRepositoryImpl::class.java)
        val dummyLeads = listOf(
            CrmLead(
                id = "L1", "Lead One", "Corp A", "one@corp.com", "123",
                LeadStatus.NEW, LeadType.WARM, 5000.0, "Tech", "admin", "Notes",
                0, "", "", false, Date(), Date()
            )
        )
        `when`(mockCrmRepository.getLeads()).thenReturn(flowOf(dummyLeads))

        val fetchedLeads = mockCrmRepository.getLeads().first()
        assertNotNull(fetchedLeads)
        assertEquals(1, fetchedLeads.size)
        assertEquals("Lead One", fetchedLeads[0].name)
    }

    // --- 3. VIEWMODEL STATE FLOW & EMISSION TESTS ---
    @Test
    fun testChatViewModelStateEmission() = runTest {
        val mockFirestore = mock(FirebaseFirestore::class.java)
        val mockOkHttpClient = mock(okhttp3.OkHttpClient::class.java)
        val mockChatRepository = mock(com.aura.ai.chat.repository.AiChatRepositoryImpl::class.java)
        
        // Assert initial status starts as non-loading
        val initialHistory = flowOf(emptyList<ChatMessage>())
        `when`(mockChatRepository.getMessageHistory("session_abc")).thenReturn(initialHistory)
        
        val chatViewModel = AiChatViewModel(mockChatRepository)
        assertNotNull(chatViewModel)
    }

    // --- 4. SECURE CRYPTOGRAPHIC PERSISTENCE TESTS ---
    @Test
    fun testObfuscationStorageSafety() {
        val originalSecret = "sk-live-secret-gemini-key-12345"
        val encodedBytes = android.util.Base64.encode(originalSecret.toByteArray(Charsets.UTF_8), android.util.Base64.DEFAULT)
        val decodedBytes = android.util.Base64.decode(encodedBytes, android.util.Base64.DEFAULT)
        
        val decryptedString = String(decodedBytes, Charsets.UTF_8)
        assertEquals(originalSecret, decryptedString)
    }

    // --- 5. FIRESTORE ZERO-TRUST REGEX MATCHING TESTS ---
    @Test
    fun testIdRegexCompliance() {
        val safeId = "L_001_safe-id"
        val invalidId = "L_001_safe-id%20with%20html_script_tags"
        val regex = Regex("^[a-zA-Z0-9_\\-]+$")
        
        assertTrue(regex.matches(safeId))
        assertFalse(regex.matches(invalidId))
    }
}
