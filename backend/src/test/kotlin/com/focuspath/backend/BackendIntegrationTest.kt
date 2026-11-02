package com.focuspath.backend

import com.fasterxml.jackson.databind.ObjectMapper
import com.focuspath.backend.repository.FriendRequestRepository
import com.focuspath.backend.repository.UserRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BackendIntegrationTest {

    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var mapper: ObjectMapper
    @Autowired lateinit var userRepository: UserRepository
    @Autowired lateinit var friendRequestRepository: FriendRequestRepository

    private fun syncUser(email: String) {
        mvc.post("/api/v1/users/sync") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email","username":"${email.substringBefore("@")}","xp":0,"coins":0,"level":1,"photoUrl":null}"""
        }.andExpect { status { isOk() } }
    }

    private fun requestAndAccept(sender: String, receiver: String) {
        mvc.post("/api/v1/friends/request") {
            param("senderEmail", sender); param("receiverEmail", receiver)
        }.andExpect { status { isOk() } }
        val receiverUser = userRepository.findByEmail(receiver).get()
        val req = friendRequestRepository.findAllByReceiverAndStatus(receiverUser, "PENDING").single()
        mvc.post("/api/v1/friends/accept/${req.id}").andExpect { status { isOk() } }
    }

    private fun friendCount(email: String): Int {
        val body = mvc.get("/api/v1/friends") { param("email", email) }
            .andExpect { status { isOk() } }.andReturn().response.contentAsString
        return mapper.readTree(body).size()
    }

    @Test
    fun `a user can accept more than one friend`() {
        listOf("ali@x.com", "ayse@x.com", "mehmet@x.com").forEach(::syncUser)
        requestAndAccept("ayse@x.com", "ali@x.com")
        requestAndAccept("mehmet@x.com", "ali@x.com") // used to throw StackOverflowError
        requestAndAccept("mehmet@x.com", "ayse@x.com")

        assertEquals(2, friendCount("ali@x.com"))
        assertEquals(2, friendCount("ayse@x.com"))
        assertEquals(2, friendCount("mehmet@x.com"))
    }

    @Test
    fun `accepting the same request twice is a no-op`() {
        listOf("ali@x.com", "ayse@x.com").forEach(::syncUser)
        requestAndAccept("ayse@x.com", "ali@x.com")
        val reqId = friendRequestRepository.findAll().single().id
        mvc.post("/api/v1/friends/accept/$reqId").andExpect { status { isOk() } }
        assertEquals("ACCEPTED", friendRequestRepository.findById(reqId).get().status)
        assertEquals(1, friendCount("ali@x.com"))
    }

    private fun task(id: Long, parentId: Long = 0) =
        """{"id":$id,"title":"t$id","notes":"","category":"c","priority":0,"isCompleted":false,"dueDate":0,"parentId":$parentId}"""

    private fun serverTaskIds(email: String): Set<Long> {
        val body = mvc.get("/api/v1/tasks") { param("email", email) }
            .andExpect { status { isOk() } }.andReturn().response.contentAsString
        return mapper.readTree(body).map { it["localId"].asLong() }.toSet()
    }

    @Test
    fun `deleted tasks and their subtasks are removed from the server`() {
        val email = "ali@x.com"
        mvc.post("/api/v1/tasks/sync") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email","tasks":[${task(1)},${task(2)},${task(3, parentId = 1)},${task(4, parentId = 1)}]}"""
        }.andExpect { status { isOk() } }
        // Another user's task with the same local id must not be touched.
        mvc.post("/api/v1/tasks/sync") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"other@x.com","tasks":[${task(1)}]}"""
        }.andExpect { status { isOk() } }
        assertEquals(setOf(1L, 2L, 3L, 4L), serverTaskIds(email))

        mvc.post("/api/v1/tasks/delete") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email","ids":[1]}"""
        }.andExpect { status { isOk() }; jsonPath("$.deleted") { value(3) } }

        assertEquals(setOf(2L), serverTaskIds(email))
        assertEquals(setOf(1L), serverTaskIds("other@x.com"))

        // Empty list / unknown user are harmless.
        mvc.post("/api/v1/tasks/delete") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email","ids":[]}"""
        }.andExpect { status { isOk() }; jsonPath("$.deleted") { value(0) } }
        mvc.post("/api/v1/tasks/delete") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"nobody@x.com","ids":[2]}"""
        }.andExpect { status { isOk() }; jsonPath("$.deleted") { value(0) } }
        assertEquals(setOf(2L), serverTaskIds(email))
    }
}
