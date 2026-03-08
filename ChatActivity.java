// ============================================================
// ফাইল: app/src/main/java/com/adquest/app/ChatActivity.java
//
// এখানে Gemini AI দিয়ে চ্যাট করা যাবে
// ============================================================

package com.adquest.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ChatActivity extends AppCompatActivity {

    // ============================================================
    // ✅ Gemini API Key এখানে বসানো হয়েছে
    // ============================================================
    private static final String GEMINI_API_KEY = "AIzaSyChBJM2r2Kr5NeYxJ-uydRgXUmGu8o3_gA";
    private static final String GEMINI_API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + GEMINI_API_KEY;

    private TextView tvChat;
    private EditText etMessage;
    private Button btnSend;
    private ScrollView scrollView;
    private StringBuilder chatHistory = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        tvChat = findViewById(R.id.tv_chat);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        scrollView = findViewById(R.id.scroll_view);

        chatHistory.append("🤖 AdQuest AI: আমি AdQuest AI! আপনাকে স্বাগত জানাই। কী জানতে চান?\n\n");
        tvChat.setText(chatHistory.toString());

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String userMessage = etMessage.getText().toString().trim();
        if (userMessage.isEmpty()) {
            Toast.makeText(this, "একটু কিছু লিখুন!", Toast.LENGTH_SHORT).show();
            return;
        }

        chatHistory.append("👤 আপনি: ").append(userMessage).append("\n\n");
        tvChat.setText(chatHistory.toString());
        etMessage.setText("");
        btnSend.setEnabled(false);

        // Gemini API কল করো
        new Thread(() -> {
            String response = callGeminiAPI(userMessage);
            runOnUiThread(() -> {
                chatHistory.append("🤖 AI: ").append(response).append("\n\n");
                tvChat.setText(chatHistory.toString());
                btnSend.setEnabled(true);
                scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
            });
        }).start();
    }

    // ============================================================
    // ✅ Gemini API কল করার ফাংশন
    // ============================================================
    private String callGeminiAPI(String userMessage) {
        try {
            URL url = new URL(GEMINI_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);

            // JSON body তৈরি করো
            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();
            part.put("text", userMessage);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

            // Request পাঠাও
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);

                JSONObject jsonResponse = new JSONObject(sb.toString());
                return jsonResponse
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text");
            } else {
                return "সার্ভারে সমস্যা হয়েছে। আবার চেষ্টা করুন।";
            }

        } catch (Exception e) {
            return "ইন্টারনেট সংযোগ চেক করুন এবং আবার চেষ্টা করুন।";
        }
    }
}
