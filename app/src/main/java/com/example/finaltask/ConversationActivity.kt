package com.example.finaltask


import android.content.Intent
import android.os.Bundle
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

class ConversationActivity : AppCompatActivity() {

    private val users = mutableListOf<User>()
    private var chatsSnapshot: DataSnapshot? = null
    private var usersSnapshot: DataSnapshot? = null
    private lateinit var adapter: UserAdapter
    private var myUid = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation)

        myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvUsers)
        val tvLogout = findViewById<TextView>(R.id.tvLogout)

        adapter = UserAdapter(users) { user ->
            val i = Intent(this, ChatActivity::class.java)
            i.putExtra("otherUid", user.uid)
            i.putExtra("otherName", user.name)
            startActivity(i)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        val root = FirebaseDatabase.getInstance().reference

        root.child("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                usersSnapshot = snapshot
                refreshList()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ConversationActivity, error.message, Toast.LENGTH_LONG).show()
            }
        })

        root.child("chats").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                chatsSnapshot = snapshot
                refreshList()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        tvLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }

    private fun refreshList() {
        val us = usersSnapshot ?: return
        users.clear()
        for (child in us.children) {
            val u = child.getValue(User::class.java) ?: continue
            if (u.uid == myUid) continue

            val chatId = if (myUid < u.uid) "${myUid}_${u.uid}" else "${u.uid}_$myUid"
            u.lastMessage = chatsSnapshot?.child(chatId)
                ?.child("lastMessage")?.getValue(String::class.java) ?: ""
            users.add(u)
        }
        adapter.notifyDataSetChanged()
    }
}