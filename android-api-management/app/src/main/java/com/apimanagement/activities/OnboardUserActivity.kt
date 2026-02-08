package com.apimanagement.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import com.apimanagement.R
import com.apimanagement.models.UserModel
import com.apimanagement.viewmodels.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class OnboardUserActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var etUsername: TextInputEditText
    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etDepartment: TextInputEditText
    private lateinit var spinnerRole: AutoCompleteTextView
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboard_user)

        initializeViews()
        setupToolbar()
        setupViewModel()
        setupRoleSpinner()
        setupClickListeners()
    }

    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        etUsername = findViewById(R.id.et_username)
        etFullName = findViewById(R.id.et_full_name)
        etEmail = findViewById(R.id.et_email)
        etPhone = findViewById(R.id.et_phone)
        etDepartment = findViewById(R.id.et_department)
        spinnerRole = findViewById(R.id.spinner_role)
        btnSave = findViewById(R.id.btn_save)
        btnCancel = findViewById(R.id.btn_cancel)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.onboard_user_title)
    }

    private fun setupViewModel() {
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]
    }

    private fun setupRoleSpinner() {
        val roles = arrayOf(
            getString(R.string.role_admin),
            getString(R.string.role_developer),
            getString(R.string.role_viewer)
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        spinnerRole.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveUser()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveUser() {
        val username = etUsername.text.toString()
        val fullName = etFullName.text.toString()
        val email = etEmail.text.toString()
        val phone = etPhone.text.toString()
        val department = etDepartment.text.toString()
        val role = spinnerRole.text.toString()

        if (validateInput(username, fullName, email, role)) {
            val user = UserModel(
                username = username,
                email = email,
                fullName = fullName,
                role = role.ifEmpty { "Developer" },
                department = department.ifEmpty { "General" },
                status = "Active",
                phoneNumber = phone
            )

            userViewModel.insertUser(user)
            Toast.makeText(this, getString(R.string.success_user_added), Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, getString(R.string.error_empty_field), Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInput(username: String, fullName: String, email: String, role: String): Boolean {
        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, getString(R.string.error_invalid_email), Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
