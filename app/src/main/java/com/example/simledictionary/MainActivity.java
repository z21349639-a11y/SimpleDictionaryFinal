package com.example.simledictionary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    ArrayList<Word> words;
    WordAdapter adapter;

    ActivityResultLauncher<Intent> addEditLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        words = new ArrayList<>();

        if (savedInstanceState != null) {
            ArrayList<String> savedWords = savedInstanceState.getStringArrayList("words");
            ArrayList<String> savedMeanings = savedInstanceState.getStringArrayList("meanings");

            if (savedWords != null && savedMeanings != null) {
                for (int i = 0; i < savedWords.size(); i++) {
                    words.add(new Word(savedWords.get(i), savedMeanings.get(i)));
                }
            }
        } else {
            words.add(new Word("Book", "A set of written pages"));
            words.add(new Word("Computer", "An electronic device"));
        }

        adapter = new WordAdapter(words, new WordAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
                intent.putExtra("word", words.get(position).getWord());
                intent.putExtra("meaning", words.get(position).getMeaning());
                intent.putExtra("position", position);
                addEditLauncher.launch(intent);
            }

            @Override
            public void onItemLongClick(int position) {
                words.remove(position);
                adapter.notifyItemRemoved(position);
                Toast.makeText(MainActivity.this, "A word is deleted", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addEditLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();

                        String word = data.getStringExtra("word");
                        String meaning = data.getStringExtra("meaning");
                        int position = data.getIntExtra("position", -1);

                        if (position == -1) {
                            words.add(new Word(word, meaning));
                            adapter.notifyItemInserted(words.size() - 1);
                            Toast.makeText(this, "A word is added", Toast.LENGTH_SHORT).show();
                        } else {
                            words.set(position, new Word(word, meaning));
                            adapter.notifyItemChanged(position);
                            Toast.makeText(this, "A word is updated", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            addEditLauncher.launch(intent);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        ArrayList<String> savedWords = new ArrayList<>();
        ArrayList<String> savedMeanings = new ArrayList<>();

        for (Word w : words) {
            savedWords.add(w.getWord());
            savedMeanings.add(w.getMeaning());
        }

        outState.putStringArrayList("words", savedWords);
        outState.putStringArrayList("meanings", savedMeanings);
    }
}