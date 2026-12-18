package com.example.studentcounter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // Firestore names used in the project
    private static final String STUDENTS_COLLECTION = "students";
    private static final String COUNTERS_COLLECTION = "counters";
    private static final String COUNTER_DOC_ID = "studentCounter";
    private static final String NEXT_NUMBER_FIELD = "nextNumber";

    private EditText etName;
    private EditText etSection;
    private Button btnSave;
    private Button btnView;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etSection = findViewById(R.id.etSection);
        btnSave = findViewById(R.id.btnSave);
        btnView = findViewById(R.id.btnView);

        btnSave.setOnClickListener(v -> saveStudent());
        btnView.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ViewStudentsActivity.class)));
    }

    private void saveStudent() {
        final String name = etName.getText().toString().trim();
        final String section = etSection.getText().toString().trim();

        // ---- 1. Validation: do not save if any field is empty ----
        if (TextUtils.isEmpty(name)) {
            etName.setError("Student name is required");
            etName.requestFocus();
            Toast.makeText(this, "Please enter the student name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(section)) {
            etSection.setError("Section is required");
            etSection.requestFocus();
            Toast.makeText(this, "Please enter the section", Toast.LENGTH_SHORT).show();
            return;
        }

        // Stop double-taps while the write is in progress
        btnSave.setEnabled(false);

        final DocumentReference counterRef =
                db.collection(COUNTERS_COLLECTION).document(COUNTER_DOC_ID);

        // ---- 2. Transaction: read counter -> create student -> bump counter ----
        // A transaction is all-or-nothing. If the student write fails, the counter
        // is NOT incremented, which is exactly what the assignment requires.
        db.runTransaction(transaction -> {
            DocumentSnapshot counterSnap = transaction.get(counterRef);

            long next = 1; // first ever record -> Student-01
            Long stored = counterSnap.getLong(NEXT_NUMBER_FIELD);
            if (stored != null) {
                next = stored;
            }

            String docId = String.format(Locale.US, "Student-%02d", next);
            DocumentReference studentRef =
                    db.collection(STUDENTS_COLLECTION).document(docId);

            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);
            student.put("number", next);               // used to sort the list
            student.put("createdAt", Timestamp.now());

            Map<String, Object> counter = new HashMap<>();
            counter.put(NEXT_NUMBER_FIELD, next + 1);

            transaction.set(studentRef, student);
            transaction.set(counterRef, counter);

            return docId;
        }).addOnSuccessListener(docId -> {
            Toast.makeText(MainActivity.this,
                    "Saved successfully as " + docId, Toast.LENGTH_LONG).show();
            etName.setText("");
            etSection.setText("");
            etName.requestFocus();
            btnSave.setEnabled(true);
        }).addOnFailureListener(e -> {
            Toast.makeText(MainActivity.this,
                    "Save failed: " + e.getMessage() + "\nThe counter was not changed.",
                    Toast.LENGTH_LONG).show();
            btnSave.setEnabled(true);
        });
    }
}
