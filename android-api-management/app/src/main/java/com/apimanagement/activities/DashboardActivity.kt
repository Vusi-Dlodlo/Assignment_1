package com.apimanagement.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.adapters.ActivityAdapter
import com.apimanagement.viewmodels.DashboardViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.navigation.NavigationView
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.widget.Toolbar
import android.widget.TextView
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var activityAdapter: ActivityAdapter

    private lateinit var tvTotalApisCount: TextView
    private lateinit var tvActiveApisCount: TextView
    private lateinit var tvTotalUsersCount: TextView
    private lateinit var tvTotalConsumersCount: TextView
    private lateinit var rvRecentActivities: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initializeViews()
        setupToolbar()
        setupDrawer()
        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        loadDashboardData()
    }

    private fun initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        toolbar = findViewById(R.id.toolbar)

        tvTotalApisCount = findViewById(R.id.tv_total_apis_count)
        tvActiveApisCount = findViewById(R.id.tv_active_apis_count)
        tvTotalUsersCount = findViewById(R.id.tv_total_users_count)
        tvTotalConsumersCount = findViewById(R.id.tv_total_consumers_count)
        rvRecentActivities = findViewById(R.id.rv_recent_activities)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.dashboard_title)
    }

    private fun setupDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setNavigationItemSelectedListener(this)
    }

    private fun setupViewModel() {
        dashboardViewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
    }

    private fun setupRecyclerView() {
        activityAdapter = ActivityAdapter(emptyList())
        rvRecentActivities.layoutManager = LinearLayoutManager(this)
        rvRecentActivities.adapter = activityAdapter
    }

    private fun setupClickListeners() {
        findViewById<MaterialButton>(R.id.btn_manage_apis).setOnClickListener {
            startActivity(Intent(this, ManageApiActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btn_manage_users).setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btn_onboard_user).setOnClickListener {
            startActivity(Intent(this, OnboardUserActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btn_add_consumer).setOnClickListener {
            startActivity(Intent(this, AddConsumerActivity::class.java))
        }
    }

    private fun loadDashboardData() {
        dashboardViewModel.dashboardData.observe(this) { data ->
            data?.let {
                tvTotalApisCount.text = it.apiStats.totalApis.toString()
                tvActiveApisCount.text = it.apiStats.activeApis.toString()
                tvTotalUsersCount.text = it.userStats.totalUsers.toString()
                tvTotalConsumersCount.text = it.consumerStats.totalConsumers.toString()

                activityAdapter.updateList(it.recentActivities)
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_dashboard -> {
                // Already on dashboard
            }
            R.id.nav_manage_apis -> {
                startActivity(Intent(this, ManageApiActivity::class.java))
            }
            R.id.nav_manage_users -> {
                startActivity(Intent(this, ManageUsersActivity::class.java))
            }
            R.id.nav_onboard_user -> {
                startActivity(Intent(this, OnboardUserActivity::class.java))
            }
            R.id.nav_add_consumer -> {
                startActivity(Intent(this, AddConsumerActivity::class.java))
            }
        }
        drawerLayout.closeDrawers()
        return true
    }

    override fun onResume() {
        super.onResume()
        dashboardViewModel.refreshDashboard()
    }
}
