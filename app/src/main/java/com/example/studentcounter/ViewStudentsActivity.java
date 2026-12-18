package com.example.studentcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewStudentsActivity extends AppCompatActivity {

    private ListView listStudents;
    private TextView tvStatus;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_students);

        listStudents = findViewById(R.id.listStudents);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);
        Button btnRefresh = findViewById(R.id.btnRefresh);

        btnRefresh.setOnClickListener(v -> loadStudents());

        loadStudents();
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        listStudents.setAdapter(null);

        FirebaseFirestore.getInstance()
                .collection("students")
                .orderBy("number")          // Student-01, Student-02, ... in numeric order
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);

                    // Empty collection -> friendly message
                    if (snapshot.isEmpty()) {
                        showStatus("No students saved yet.\nGo back and save a student first.");
                        return;
                    }

                    List<String> rows = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String name = doc.getString("name");
                        String section = doc.getString("section");
                        rows.add(doc.getId()
                                + "\nName: " + (name == null ? "-" : name)
                                + "\nSection: " + (section == null ? "-" : section));
                    }

                    listStudents.setAdapter(new ArrayAdapter<String>(
                            ViewStudentsActivity.this,
                            android.R.layout.simple_list_item_1,
                            rows));
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    showStatus("Could not load students.\nCheck your internet connection and try again.\n\n("
                            + e.getMessage() + ")");
                });
    }

    private void showStatus(String message) {
        tvStatus.setText(message);
        tvStatus.setVisibility(View.VISIBLE);
    }
}
