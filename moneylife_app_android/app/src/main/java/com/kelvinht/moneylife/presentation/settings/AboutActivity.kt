package com.kelvinht.moneylife.presentation.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kelvinht.moneylife.BuildConfig
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.databinding.ActivityAboutBinding
import com.kelvinht.moneylife.presentation.privacy.PrivacyPolicyActivity

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.textVersion.text = getString(R.string.about_version_format, BuildConfig.VERSION_NAME)
        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonProject.setOnClickListener { openLink(R.string.about_project_url) }
        binding.buttonFeedback.setOnClickListener { openLink(R.string.about_feedback_url) }
        binding.buttonPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
    }

    private fun openLink(resource: Int) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(resource))))
        } catch (exception: ActivityNotFoundException) {
            Toast.makeText(this, R.string.about_no_browser, Toast.LENGTH_LONG).show()
        }
    }
}
