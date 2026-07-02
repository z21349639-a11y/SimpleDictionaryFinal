package com.example.simledictionary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditActivity extends AppCompatActivity {

    EditText edtWord, edtMeaning;
    Button btnSave;
    int position = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        edtWord = findViewById(R.id.edtWord);
        edtMeaning = findViewById(R.id.edtMeaning);
        btnSave = findViewById(R.id.btnSave);

        Intent intent = getIntent();

        if (intent.hasExtra("word")) {
            edtWord.setText(intent.getStringExtra("word"));
            edtMeaning.setText(intent.getStringExtra("meaning"));
            position = intent.getIntExtra("position", -1);
        }

        btnSave.setOnClickListener(v -> {
            String word = edtWord.getText().toString().trim();
            String meaning = edtMeaning.getText().toString().trim();

            if (word.isEmpty() || meaning.isEmpty()) {
                Toast.makeText(this, "Please enter word and meaning", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("word", word);
            resultIntent.putExtra("meaning", meaning);
            resultIntent.putExtra("position", position);

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}