package com.masterazazel.report

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val red = Color.rgb(255, 36, 56)
    private val bg = Color.rgb(7, 7, 7)
    private lateinit var content: LinearLayout
    private lateinit var reportedNumber: EditText
    private lateinit var ownNumber: EditText
    private lateinit var reportReason: Spinner
    private lateinit var reportDetails: EditText
    private lateinit var appealDetails: EditText
    private lateinit var preview: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 18)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "MASTER AZAZEL REPORT"
            textSize = 24f; setTextColor(red); gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, 12, 0, 4)
        })
        content.addView(label("BAN CENTER · REPORT ABUSE OR APPEAL YOUR OWN ACCOUNT"))

        content.addView(button("REPORT AN ABUSIVE ACCOUNT").apply {
            setOnClickListener { showReportSection() }
        }, params())
        content.addView(button("APPEAL MY OWN BANNED ACCOUNT").apply {
            setOnClickListener { showAppealSection() }
        }, params())

        preview = TextView(this).apply {
            text = "Choose a Ban Center option above."
            textSize = 14f; setTextColor(0xffeeeeee.toInt())
            setPadding(14, 14, 14, 14); setBackgroundColor(0xff151010.toInt())
        }
        content.addView(preview, params())
        content.addView(button("OPEN OFFICIAL WHATSAPP SUPPORT").apply {
            setOnClickListener { openSupport() }
        }, params())
        content.addView(TextView(this).apply {
            text = "Reports are prepared for your review. Sending is done by you through the official support channel. False, duplicate, or mass reports are not supported."
            textSize = 12f; setTextColor(0xffb8a5a8.toInt()); setPadding(4, 14, 4, 8)
        })
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun showReportSection() {
        content.removeViews(3, content.childCount - 3)
        content.addView(label("REPORT GENUINE ABUSE"))
        reportedNumber = edit("Reported WhatsApp number with country code")
        content.addView(reportedNumber, params())
        reportReason = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Select reason", "Spam", "Harassment", "Impersonation", "Scam or fraud", "Threats", "Other abuse"))
        }
        content.addView(reportReason, params())
        reportDetails = edit("Describe the incident factually", multiline = true)
        content.addView(reportDetails, params())
        content.addView(button("GENERATE ABUSE REPORT").apply {
            setOnClickListener {
                val text = buildAbuseReport()
                preview.text = text
                if (text.startsWith("Please")) toast(text)
            }
        }, params())
        content.addView(button("EMAIL SUPPORT WITH REPORT").apply {
            setOnClickListener { emailReport(buildAbuseReport(), "WhatsApp abuse report") }
        }, params())
    }

    private fun showAppealSection() {
        content.removeViews(3, content.childCount - 3)
        content.addView(label("APPEAL YOUR OWN ACCOUNT"))
        ownNumber = edit("Your WhatsApp number with country code")
        content.addView(ownNumber, params())
        appealDetails = edit("Explain why you believe the ban was a mistake. Include relevant context.", multiline = true)
        content.addView(appealDetails, params())
        content.addView(button("GENERATE BAN APPEAL").apply {
            setOnClickListener {
                val text = buildAppeal()
                preview.text = text
                if (text.startsWith("Please")) toast(text)
            }
        }, params())
        content.addView(button("EMAIL SUPPORT WITH APPEAL").apply {
            setOnClickListener { emailReport(buildAppeal(), "WhatsApp account ban appeal") }
        }, params())
    }

    private fun buildAbuseReport(): String {
        val n = reportedNumber.text.toString().trim()
        val reason = reportReason.selectedItem?.toString() ?: "Other"
        val detail = reportDetails.text.toString().trim()
        if (n.isBlank() || reason == "Select reason" || detail.isBlank())
            return "Please enter the number, select a reason, and describe the incident."
        return "WhatsApp abuse report\n\nReported number: $n\nReason: $reason\nDetails: $detail\n\nPlease review this report under WhatsApp policies. Supporting evidence can be provided if requested."
    }

    private fun buildAppeal(): String {
        val n = ownNumber.text.toString().trim()
        val detail = appealDetails.text.toString().trim()
        if (n.isBlank() || detail.isBlank())
            return "Please enter your own number and explain your appeal."
        return "WhatsApp account ban appeal\n\nMy WhatsApp number: $n\n\nReason for appeal: $detail\n\nI believe my account may have been banned in error. Please review my account and let me know if further information is required."
    }

    private fun emailReport(body: String, subject: String) {
        if (body.startsWith("Please")) { toast(body); return }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@support.whatsapp.com")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try { startActivity(Intent.createChooser(intent, "Choose email app")) }
        catch (_: Exception) { toast("No email app is available. You can use the official support website.") }
    }

    private fun openSupport() {
        startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse("https://www.whatsapp.com/contact/?subject=messenger")))
    }

    private fun edit(hintText: String, multiline: Boolean = false) = EditText(this).apply {
        hint = hintText; setHintTextColor(0xff8c8585.toInt()); setTextColor(Color.WHITE)
        setPadding(14, 12, 14, 12); setBackgroundColor(0xff1b1113.toInt())
        if (multiline) { minLines = 4; gravity = Gravity.TOP } else setSingleLine(true)
    }
    private fun label(s: String) = TextView(this).apply {
        text = s; textSize = 11f; setTextColor(0xffff8793.toInt())
        gravity = Gravity.CENTER; setPadding(0, 12, 0, 12)
    }
    private fun params() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }
    private fun button(t: String) = Button(this).apply {
        text = t; setTextColor(Color.WHITE); textSize = 13f
        setBackgroundColor(0xff741b29.toInt()); isAllCaps = false
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
