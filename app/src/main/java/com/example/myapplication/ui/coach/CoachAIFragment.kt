package com.example.myapplication.ui.coach

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
import com.example.myapplication.data.model.User
import com.example.myapplication.data.remote.FirebaseModule
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.Locale
import java.util.concurrent.TimeUnit

class CoachAIFragment : Fragment(R.layout.fragment_coach_ai) {

    private lateinit var recyclerChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: LinearLayout
    private lateinit var chatAdapter: ChatAdapter

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var apiService: CoachApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerChat = view.findViewById(R.id.recyclerChat)
        etMessage = view.findViewById(R.id.etMessage)
        btnSend = view.findViewById(R.id.btnSend)

        chatAdapter = ChatAdapter(messages)
        recyclerChat.layoutManager = LinearLayoutManager(requireContext())
        recyclerChat.adapter = chatAdapter

        setupRetrofit()

        if (messages.isEmpty()) {
            chatAdapter.addMessage(
                ChatMessage(
                    "assistant",
                    "Salut! Sunt Coach AI, asistentul tău fitness. Te pot ajuta cu antrenamente, alimentație, slăbire sau masă musculară. Cu ce vrei să începem?"
                )
            )
        }

        btnSend.setOnClickListener {
            val userText = etMessage.text.toString().trim()
            if (userText.isNotEmpty()) {
                chatAdapter.addMessage(ChatMessage("user", userText))
                etMessage.setText("")
                recyclerChat.scrollToPosition(chatAdapter.itemCount - 1)
                sendMessageToBackend(userText)
            }
        }
    }

    private fun setupRetrofit() {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(CoachApiService::class.java)
    }

    private fun sendMessageToBackend(userText: String) {
        val currentUser = FirebaseModule.auth.currentUser

        if (currentUser == null) {
            sendRequestWithProfile(userText, null)
            return
        }

        FirebaseModule.database.reference
            .child("users")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(User::class.java)
                sendRequestWithProfile(userText, user)
            }
            .addOnFailureListener {
                sendRequestWithProfile(userText, null)
            }
    }

    private fun sendRequestWithProfile(userText: String, user: User?) {
        val place = UserProfilePrefs.getTrainingPlace(requireContext())
        val placeText = if (place == "gym") "sală" else "acasă"

        val goalText = mapGoalToRomanian(user?.goal)
        val levelText = mapLevelToRomanian(user?.activityLevel)

        val contextualMessage = buildString {
            append("Mesaj utilizator: $userText")
            append("\n\n")
            append("Context profil utilizator:")
            append("\n- Obiectiv: $goalText")
            append("\n- Nivel activitate: $levelText")
            append("\n- Loc antrenament preferat: $placeText")
            append("\n\n")
            append("Folosește contextul doar dacă este relevant. Dacă mesajul este doar un salut, răspunde scurt, natural și prietenos, fără recomandări prea specifice.")
        }

        val requestMessages = mutableListOf<ApiMessage>()

        requestMessages.add(
            ApiMessage(
                role = "user",
                content = contextualMessage
            )
        )

        val request = ChatRequest(messages = requestMessages)

        apiService.sendChat(request).enqueue(object : Callback<ChatResponse> {
            override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                val reply = response.body()?.reply?.trim()

                if (!reply.isNullOrEmpty()) {
                    addAssistantMessage(reply)
                } else {
                    addAssistantMessage("Nu am putut genera un răspuns acum. Încearcă din nou.")
                }
            }

            override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                addAssistantMessage("Nu m-am putut conecta la server. Verifică backend-ul și încearcă din nou.")
            }
        })
    }

    private fun addAssistantMessage(message: String) {
        chatAdapter.addMessage(ChatMessage("assistant", message))
        recyclerChat.scrollToPosition(chatAdapter.itemCount - 1)
    }

    private fun mapGoalToRomanian(goal: String?): String {
        val normalized = normalize(goal.orEmpty())

        return when {
            normalized.contains("weight loss") || normalized.contains("slab") -> "slăbire"
            normalized.contains("muscle") || normalized.contains("masa") -> "creștere masă musculară"
            normalized.contains("maint") || normalized.contains("mentin") -> "menținere"
            else -> "menținere"
        }
    }

    private fun mapLevelToRomanian(level: String?): String {
        val normalized = normalize(level.orEmpty())

        return when {
            normalized.contains("beginner") || normalized.contains("incep") -> "începător"
            normalized.contains("intermediate") || normalized.contains("mediu") -> "mediu"
            normalized.contains("advanced") || normalized.contains("avans") -> "avansat"
            else -> "începător"
        }
    }

    private fun normalize(value: String): String {
        return value.lowercase(Locale.getDefault())
            .replace("ă", "a")
            .replace("â", "a")
            .replace("î", "i")
            .replace("ș", "s")
            .replace("ş", "s")
            .replace("ț", "t")
            .replace("ţ", "t")
    }
}

