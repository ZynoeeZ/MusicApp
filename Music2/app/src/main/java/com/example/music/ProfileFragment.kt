package com.example.music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    // Sử dụng biến Boolean đơn giản để giả lập trạng thái đăng nhập
    private var isLoggedIn = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.activity_profile, container, false)

        val layoutLoggedOut = view.findViewById<View>(R.id.layoutLoggedOut)
        val layoutLoggedIn = view.findViewById<View>(R.id.layoutLoggedIn)
        val txtUserName = view.findViewById<TextView>(R.id.txtUserName)

        val btnLogin = view.findViewById<View>(R.id.btnLogin)
        val btnLogout = view.findViewById<View>(R.id.btnLogout)

        // Hàm cập nhật giao diện
        fun updateUI() {
            if (isLoggedIn) {
                layoutLoggedOut.visibility = View.GONE
                layoutLoggedIn.visibility = View.VISIBLE
                txtUserName.text = "Chào, Người dùng!" // Tên mặc định
            } else {
                layoutLoggedOut.visibility = View.VISIBLE
                layoutLoggedIn.visibility = View.GONE
            }
        }

        // Xử lý sự kiện đăng nhập (Giả lập)
        btnLogin.setOnClickListener {
            isLoggedIn = true
            updateUI()
            Toast.makeText(requireContext(), "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
        }

        // Xử lý sự kiện đăng xuất
        btnLogout.setOnClickListener {
            isLoggedIn = false
            updateUI()
            Toast.makeText(requireContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show()
        }

        updateUI()
        return view
    }
}