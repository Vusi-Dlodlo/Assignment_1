package com.apimanagement.activities

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.adapters.ApiAdapter
import com.apimanagement.models.ApiModel
import com.apimanagement.viewmodels.ApiViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class ManageApiActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var etSearch: TextInputEditText
    private lateinit var rvApis: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabAddApi: FloatingActionButton

    private lateinit var apiViewModel: ApiViewModel
    private lateinit var apiAdapter: ApiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_api)

        initializeViews()
        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupSearchListener()
        observeApis()
    }

    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        etSearch = findViewById(R.id.et_search)
        rvApis = findViewById(R.id.rv_apis)
        tvEmptyState = findViewById(R.id.tv_empty_state)
        fabAddApi = findViewById(R.id.fab_add_api)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.manage_api_title)
    }

    private fun setupViewModel() {
        apiViewModel = ViewModelProvider(this)[ApiViewModel::class.java]
    }

    private fun setupRecyclerView() {
        apiAdapter = ApiAdapter(emptyList()) { api ->
            showApiDetailsDialog(api)
        }
        rvApis.layoutManager = LinearLayoutManager(this)
        rvApis.adapter = apiAdapter
    }

    private fun setupSearchListener() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterApis(s.toString())
            }
        })

        fabAddApi.setOnClickListener {
            showAddApiDialog()
        }
    }

    private fun observeApis() {
        apiViewModel.allApis.observe(this) { apis ->
            if (apis.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                rvApis.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvApis.visibility = View.VISIBLE
                apiAdapter.updateList(apis)
            }
        }
    }

    private fun filterApis(query: String) {
        apiViewModel.allApis.value?.let { apis ->
            val filtered = apis.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.endpoint.contains(query, ignoreCase = true)
            }
            apiAdapter.updateList(filtered)
        }
    }

    private fun showAddApiDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_api, null)
        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.add_new_api))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.btn_save), null)
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val etName = dialogView.findViewById<EditText>(R.id.et_api_name)
                val etEndpoint = dialogView.findViewById<EditText>(R.id.et_api_endpoint)
                val etMethod = dialogView.findViewById<EditText>(R.id.et_api_method)
                val etVersion = dialogView.findViewById<EditText>(R.id.et_api_version)
                val etDescription = dialogView.findViewById<EditText>(R.id.et_api_description)

                val name = etName.text.toString()
                val endpoint = etEndpoint.text.toString()
                val method = etMethod.text.toString()
                val version = etVersion.text.toString()
                val description = etDescription.text.toString()

                if (name.isNotEmpty() && endpoint.isNotEmpty()) {
                    val api = ApiModel(
                        name = name,
                        endpoint = endpoint,
                        method = method.ifEmpty { "GET" },
                        description = description,
                        version = version.ifEmpty { "v1.0" },
                        status = "Active",
                        category = "General",
                        baseUrl = "https://api.example.com"
                    )
                    apiViewModel.insertApi(api)
                    Toast.makeText(this, getString(R.string.success_api_added), Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, getString(R.string.error_empty_field), Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showApiDetailsDialog(api: ApiModel) {
        AlertDialog.Builder(this)
            .setTitle(api.name)
            .setMessage("Endpoint: ${api.endpoint}\nMethod: ${api.method}\nVersion: ${api.version}\nStatus: ${api.status}")
            .setPositiveButton("OK", null)
            .setNegativeButton(getString(R.string.btn_delete)) { _, _ ->
                apiViewModel.deleteApi(api)
                Toast.makeText(this, getString(R.string.success_api_deleted), Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
