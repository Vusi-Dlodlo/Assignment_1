package com.apimanagement.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.adapters.UserAdapter
import com.apimanagement.models.UserModel
import com.apimanagement.viewmodels.UserViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var etSearch: TextInputEditText
    private lateinit var rvUsers: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabFilterUsers: FloatingActionButton

    private lateinit var userViewModel: UserViewModel
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_users)

        initializeViews()
        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupSearchListener()
        observeUsers()
    }

    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        etSearch = findViewById(R.id.et_search)
        rvUsers = findViewById(R.id.rv_users)
        tvEmptyState = findViewById(R.id.tv_empty_state)
        fabFilterUsers = findViewById(R.id.fab_filter_users)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.manage_users_title)
    }

    private fun setupViewModel() {
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(emptyList()) { user ->
            showUserDetailsDialog(user)
        }
        rvUsers.layoutManager = LinearLayoutManager(this)
        rvUsers.adapter = userAdapter
    }

    private fun setupSearchListener() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterUsers(s.toString())
            }
        })

        fabFilterUsers.setOnClickListener {
            showFilterDialog()
        }
    }

    private fun observeUsers() {
        userViewModel.allUsers.observe(this) { users ->
            if (users.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                rvUsers.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvUsers.visibility = View.VISIBLE
                userAdapter.updateList(users)
            }
        }
    }

    private fun filterUsers(query: String) {
        userViewModel.allUsers.value?.let { users ->
            val filtered = users.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true) ||
                it.username.contains(query, ignoreCase = true)
            }
            userAdapter.updateList(filtered)
        }
    }

    private fun showFilterDialog() {
        val options = arrayOf("All Users", "Active", "Inactive", "Pending", "Admins", "Developers")
        AlertDialog.Builder(this)
            .setTitle("Filter Users")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> observeUsers()
                    1 -> filterByStatus("Active")
                    2 -> filterByStatus("Inactive")
                    3 -> filterByStatus("Pending")
                    4 -> filterByRole("Admin")
                    5 -> filterByRole("Developer")
                }
            }
            .show()
    }

    private fun filterByStatus(status: String) {
        userViewModel.getUsersByStatus(status).observe(this) { users ->
            userAdapter.updateList(users)
        }
    }

    private fun filterByRole(role: String) {
        userViewModel.getUsersByRole(role).observe(this) { users ->
            userAdapter.updateList(users)
        }
    }

    private fun showUserDetailsDialog(user: UserModel) {
        AlertDialog.Builder(this)
            .setTitle(user.fullName)
            .setMessage("""
                Username: ${user.username}
                Email: ${user.email}
                Role: ${user.role}
                Department: ${user.department}
                Status: ${user.status}
                Phone: ${user.phoneNumber}
            """.trimIndent())
            .setPositiveButton("OK", null)
            .setNegativeButton(getString(R.string.btn_delete)) { _, _ ->
                userViewModel.deleteUser(user)
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
