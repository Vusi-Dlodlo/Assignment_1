package com.apimanagement.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import com.apimanagement.R
import com.apimanagement.models.ConsumerModel
import com.apimanagement.viewmodels.ConsumerViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.UUID

class AddConsumerActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var etConsumerName: TextInputEditText
    private lateinit var etCompanyName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etContactPerson: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var spinnerTier: AutoCompleteTextView
    private lateinit var etRateLimit: TextInputEditText
    private lateinit var etApiKey: TextInputEditText
    private lateinit var btnGenerateKey: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    private lateinit var consumerViewModel: ConsumerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_consumer)

        initializeViews()
        setupToolbar()
        setupViewModel()
        setupTierSpinner()
        setupClickListeners()
    }

    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        etConsumerName = findViewById(R.id.et_consumer_name)
        etCompanyName = findViewById(R.id.et_company_name)
        etEmail = findViewById(R.id.et_email)
        etContactPerson = findViewById(R.id.et_contact_person)
        etPhone = findViewById(R.id.et_phone)
        spinnerTier = findViewById(R.id.spinner_tier)
        etRateLimit = findViewById(R.id.et_rate_limit)
        etApiKey = findViewById(R.id.et_api_key)
        btnGenerateKey = findViewById(R.id.btn_generate_key)
        btnSave = findViewById(R.id.btn_save)
        btnCancel = findViewById(R.id.btn_cancel)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.add_consumer_title)
    }

    private fun setupViewModel() {
        consumerViewModel = ViewModelProvider(this)[ConsumerViewModel::class.java]
    }

    private fun setupTierSpinner() {
        val tiers = arrayOf(
            getString(R.string.tier_free),
            getString(R.string.tier_basic),
            getString(R.string.tier_premium),
            getString(R.string.tier_enterprise)
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, tiers)
        spinnerTier.setAdapter(adapter)

        spinnerTier.setOnItemClickListener { _, _, position, _ ->
            updateRateLimitForTier(tiers[position])
        }
    }

    private fun setupClickListeners() {
        btnGenerateKey.setOnClickListener {
            generateApiKey()
        }

        btnSave.setOnClickListener {
            saveConsumer()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun generateApiKey() {
        val apiKey = "ak_" + UUID.randomUUID().toString().replace("-", "")
        etApiKey.setText(apiKey)
    }

    private fun updateRateLimitForTier(tier: String) {
        val rateLimit = when (tier) {
            getString(R.string.tier_free) -> "60"
            getString(R.string.tier_basic) -> "300"
            getString(R.string.tier_premium) -> "1000"
            getString(R.string.tier_enterprise) -> "5000"
            else -> "60"
        }
        etRateLimit.setText(rateLimit)
    }

    private fun saveConsumer() {
        val name = etConsumerName.text.toString()
        val companyName = etCompanyName.text.toString()
        val email = etEmail.text.toString()
        val contactPerson = etContactPerson.text.toString()
        val phone = etPhone.text.toString()
        val tier = spinnerTier.text.toString()
        val rateLimitStr = etRateLimit.text.toString()
        val apiKey = etApiKey.text.toString()

        if (validateInput(name, companyName, email, apiKey)) {
            val rateLimit = rateLimitStr.toIntOrNull() ?: 60

            val consumer = ConsumerModel(
                name = name,
                companyName = companyName,
                email = email,
                apiKey = apiKey,
                status = "Active",
                subscriptionTier = tier.ifEmpty { "Free" },
                rateLimit = rateLimit,
                contactPerson = contactPerson,
                phoneNumber = phone,
                expiryDate = System.currentTimeMillis() + (365 * 24 * 60 * 60 * 1000L) // 1 year from now
            )

            consumerViewModel.insertConsumer(consumer)
            Toast.makeText(this, getString(R.string.success_consumer_added), Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, getString(R.string.error_empty_field), Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInput(name: String, companyName: String, email: String, apiKey: String): Boolean {
        if (name.isEmpty() || companyName.isEmpty() || email.isEmpty() || apiKey.isEmpty()) {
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
