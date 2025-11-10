package com.example.livescoreapp;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class HelpAndSupportActivity extends AppCompatActivity {

    private Button usageGuideTab, faqsTab, contactTab, legalTab;
    private View usageGuideBorder, faqsBorder, contactBorder, legalBorder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_and_support);

        ImageButton backButton = findViewById(R.id.back_button);

        usageGuideTab = findViewById(R.id.usage_guide_tab);
        faqsTab = findViewById(R.id.faqs_tab);
        contactTab = findViewById(R.id.contact_tab);
        legalTab = findViewById(R.id.legal_tab);

        usageGuideBorder = findViewById(R.id.usage_guide_border);
        faqsBorder = findViewById(R.id.faqs_border);
        contactBorder = findViewById(R.id.contact_border);
        legalBorder = findViewById(R.id.legal_border);

        usageGuideTab.setOnClickListener(v -> switchFragment(new UsageGuideFragment(), usageGuideTab));
        faqsTab.setOnClickListener(v -> switchFragment(new FAQsFragment(), faqsTab));
        contactTab.setOnClickListener(v -> switchFragment(new ContactFragment(), contactTab));
        legalTab.setOnClickListener(v -> switchFragment(new LegalFragment(), legalTab));

        backButton.setOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            switchFragment(new FAQsFragment(), faqsTab); // Default selected tab
        }
    }

    private void switchFragment(Fragment fragment, Button selectedTab) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

        updateTabState(selectedTab);
    }

    private void updateTabState(Button selectedButton) {
        // Reset all borders
        usageGuideBorder.setBackgroundColor(Color.TRANSPARENT);
        faqsBorder.setBackgroundColor(Color.TRANSPARENT);
        contactBorder.setBackgroundColor(Color.TRANSPARENT);
        legalBorder.setBackgroundColor(Color.TRANSPARENT);

        // Reset all text colors
        usageGuideTab.setTextColor(Color.BLACK);
        faqsTab.setTextColor(Color.BLACK);
        contactTab.setTextColor(Color.BLACK);
        legalTab.setTextColor(Color.BLACK);

        // Highlight selected
        if (selectedButton == usageGuideTab) {
            usageGuideBorder.setBackgroundColor(Color.parseColor("#4CAF50"));
            usageGuideTab.setTextColor(Color.parseColor("#4CAF50"));
        } else if (selectedButton == faqsTab) {
            faqsBorder.setBackgroundColor(Color.parseColor("#4CAF50"));
            faqsTab.setTextColor(Color.parseColor("#4CAF50"));
        } else if (selectedButton == contactTab) {
            contactBorder.setBackgroundColor(Color.parseColor("#4CAF50"));
            contactTab.setTextColor(Color.parseColor("#4CAF50"));
        } else if (selectedButton == legalTab) {
            legalBorder.setBackgroundColor(Color.parseColor("#4CAF50"));
            legalTab.setTextColor(Color.parseColor("#4CAF50"));
        }
    }
}
