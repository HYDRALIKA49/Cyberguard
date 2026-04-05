package com.example.cyberguard

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.example.cyberguard.auth.LoginActivity
import com.example.cyberguard.auth.SessionManager
import com.example.cyberguard.databinding.ActivityMainBinding
import com.example.cyberguard.fragments.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sessionManager: SessionManager
    private var currentMenuItemId = R.id.nav_dashboard

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Setup header with animations
        val headerView = binding.navView.getHeaderView(0)
        headerView.findViewById<TextView>(R.id.tvUsername).text = sessionManager.getUsername() ?: "Guest"

        // Animate header elements
        animateHeaderElements(headerView)

        drawerLayout = binding.drawerLayout
        binding.navView.setNavigationItemSelectedListener(this)

        // Set custom animation for drawer
        drawerLayout.setDrawerListener(object : DrawerLayout.DrawerListener {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                // Animate content scale when drawer slides
                val scale = 1 - (slideOffset * 0.15f)
                binding.contentFrame.animate()
                    .scaleX(scale)
                    .scaleY(scale)
                    .setDuration(0)
                    .start()

                // Animate toolbar alpha
                binding.toolbar.alpha = 1 - (slideOffset * 0.3f)
            }

            override fun onDrawerOpened(drawerView: View) {
                animateMenuItems()
            }

            override fun onDrawerClosed(drawerView: View) {
                // Reset content scale
                binding.contentFrame.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .start()

                // Reset toolbar alpha
                binding.toolbar.animate()
                    .alpha(1f)
                    .setDuration(200)
                    .start()
            }

            override fun onDrawerStateChanged(newState: Int) {}
        })

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_menu)

        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
            binding.navView.setCheckedItem(R.id.nav_dashboard)
        }
    }

    private fun animateHeaderElements(headerView: View) {
        val tvUsername = headerView.findViewById<TextView>(R.id.tvUsername)
        val tvEmail = headerView.findViewById<TextView>(R.id.tvEmail)
        val chipSecurity = headerView.findViewById<View>(R.id.chipSecurity)

        // Animate username
        tvUsername.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(100)
            .start()

        // Animate email
        tvEmail.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(200)
            .start()

        // Animate security chip
        chipSecurity.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(300)
            .setStartDelay(300)
            .start()
    }

    private fun animateMenuItems() {
        val menuView = binding.navView.getChildAt(0) as? androidx.recyclerview.widget.RecyclerView ?: return

        for (i in 0 until menuView.childCount) {
            val child = menuView.getChildAt(i)
            child.alpha = 0f
            child.translationX = -100f

            child.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(300)
                .setStartDelay((i * 50).toLong())
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                drawerLayout.openDrawer(GravityCompat.START)
                animateMenuIcon()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun animateMenuIcon() {
        binding.toolbar.navigationIcon?.let { icon ->
            icon.animate()
                .rotation(90f)
                .setDuration(300)
                .withEndAction {
                    icon.animate()
                        .rotation(0f)
                        .setDuration(300)
                        .start()
                }
                .start()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        // Handle navigation
        when (item.itemId) {
            R.id.nav_dashboard -> loadFragment(DashboardFragment())
            R.id.nav_risk -> loadFragment(RiskAnalyzerFragment())
            R.id.nav_auth -> loadFragment(AuthenticationFragment())
            R.id.nav_crypto -> loadFragment(CryptographyFragment())
            R.id.nav_attack -> loadFragment(AttackLabFragment())
            R.id.nav_forensic -> loadFragment(ForensicsFragment())
            R.id.nav_law -> loadFragment(CyberLawFragment())
            R.id.nav_logout -> showLogoutDialog()
        }

        // Animate the clicked item
        animateMenuItemClick(item)

        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun animateMenuItemClick(item: MenuItem) {
        // Pulse animation on content
        val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.menu_item_pulse)
        binding.contentFrame.startAnimation(pulseAnim)

        // Animate the toolbar title change
        val titleAnim = ObjectAnimator.ofFloat(binding.toolbar, "alpha", 1f, 0.5f, 1f)
        titleAnim.duration = 300
        titleAnim.start()
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                // Animate logout
                binding.contentFrame.animate()
                    .alpha(0f)
                    .scaleX(0.9f)
                    .scaleY(0.9f)
                    .setDuration(300)
                    .withEndAction {
                        sessionManager.logout()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    }
                    .start()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun loadFragment(fragment: Fragment) {
        supportActionBar?.title = when (fragment) {
            is DashboardFragment -> "CyberGuard"
            is RiskAnalyzerFragment -> "Risk Analyzer"
            is AuthenticationFragment -> "Password Checker"
            is CryptographyFragment -> "Encryption Tool"
            is AttackLabFragment -> "Attack Laboratory"
            is ForensicsFragment -> "Forensics Lab"
            is CyberLawFragment -> "Cyber Law"
            else -> "CyberGuard"
        }

        // Animate fragment transition
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.fade_out
            )
            .replace(R.id.contentFrame, fragment)
            .commit()
    }
}