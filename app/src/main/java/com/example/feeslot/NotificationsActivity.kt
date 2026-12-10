package com.example.feeslot

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityNotificationsBinding

class NotificationsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }
        val adapter = NotificationAdapter()
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        val list = AppDb.get(this).notifications().forUser(Session.id(this))
        adapter.submit(list)
        b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }
}
