package com.example.livescoreapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class FAQsFragment extends Fragment {

    private class FAQItem {
        RelativeLayout header;
        TextView answer;
        ImageView toggle;

        FAQItem(RelativeLayout header, TextView answer, ImageView toggle) {
            this.header = header;
            this.answer = answer;
            this.toggle = toggle;
        }
    }

    private final List<FAQItem> faqItems = new ArrayList<>();

    public FAQsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_faqs, container, false);

        // Add all FAQ items
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q1_header),
                view.findViewById(R.id.faq_q1_answer),
                view.findViewById(R.id.faq_q1_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q2_header),
                view.findViewById(R.id.faq_q2_answer),
                view.findViewById(R.id.faq_q2_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q3_header),
                view.findViewById(R.id.faq_q3_answer),
                view.findViewById(R.id.faq_q3_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q4_header),
                view.findViewById(R.id.faq_q4_answer),
                view.findViewById(R.id.faq_q4_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q5_header),
                view.findViewById(R.id.faq_q5_answer),
                view.findViewById(R.id.faq_q5_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q6_header),
                view.findViewById(R.id.faq_q6_answer),
                view.findViewById(R.id.faq_q6_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q7_header),
                view.findViewById(R.id.faq_q7_answer),
                view.findViewById(R.id.faq_q7_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q8_header),
                view.findViewById(R.id.faq_q8_answer),
                view.findViewById(R.id.faq_q8_toggle)
        ));
        faqItems.add(new FAQItem(
                view.findViewById(R.id.faq_q9_header),
                view.findViewById(R.id.faq_q9_answer),
                view.findViewById(R.id.faq_q9_toggle)
        ));


        // Set click listeners for each FAQ header
        for (FAQItem item : faqItems) {
            item.header.setOnClickListener(v -> toggleFAQ(item));
        }

        return view;
    }

    private void toggleFAQ(FAQItem selectedItem) {
        for (FAQItem item : faqItems) {
            if (item == selectedItem) {
                // Toggle selected item
                if (item.answer.getVisibility() == View.VISIBLE) {
                    item.answer.setVisibility(View.GONE);
                    item.toggle.setImageResource(R.drawable.ic_expand_more);
                } else {
                    item.answer.setVisibility(View.VISIBLE);
                    item.toggle.setImageResource(R.drawable.ic_expand_less);
                }
            } else {
                // Collapse others
                item.answer.setVisibility(View.GONE);
                item.toggle.setImageResource(R.drawable.ic_expand_more);
            }
        }
    }
}
