package com.example.finaltask



import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatActivity : AppCompatActivity() {

    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val otherUid = intent.getStringExtra("otherUid") ?: ""
        val otherName = intent.getStringExtra("otherName") ?: ""

        // Dono users ke uid se ek hi chatId banta hai (order same rahega)
        val chatId = if (myUid < otherUid) "${myUid}_$otherUid" else "${otherUid}_$myUid"

        val tvChatName = findViewById<TextView>(R.id.tvChatName)
        val rv = findViewById<RecyclerView>(R.id.rvMessages)
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend = findViewById<Button>(R.id.btnSend)

        tvChatName.text = otherName

        val adapter = ChatMessageAdapter(messages, myUid)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        val db = FirebaseDatabase.getInstance().reference
        val messagesRef = db.child("chats").child(chatId).child("messages")

        // Live messages sunna
        messagesRef.orderByChild("timestamp")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    messages.clear()
                    for (child in snapshot.children) {
                        child.getValue(ChatMessage::class.java)?.let { messages.add(it) }
                    }
                    adapter.notifyDataSetChanged()
                    if (messages.isNotEmpty()) rv.scrollToPosition(messages.size - 1)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@ChatActivity, error.message, Toast.LENGTH_LONG).show()
                }
            })

        // Message bhejna
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            val time = System.currentTimeMillis()
            val msg = ChatMessage(myUid, text, time)

            messagesRef.push().setValue(msg)
                .addOnSuccessListener { etMessage.text.clear() }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }

            // Conversations list mein "last message" dikhane ke liye
            db.child("chats").child(chatId).child("lastMessage").setValue(text)
            db.child("chats").child(chatId).child("lastTime").setValue(time)
        }
    }
}