package com.example.invaders2;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import org.w3c.dom.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class ScoreActivity extends AppCompatActivity {

    public String score = null;
    public String lost = "";
    Button btnMainMenu;
    FirebaseFirestore db;
    FirebaseAuth auth;
    FirebaseUser user;
    String email = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);
        btnMainMenu = findViewById(R.id.btnMainMenu);

        btnMainMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        if (user != null){
            email = user.getEmail();
        }

        db = FirebaseFirestore.getInstance();

        System.out.println("e evo kolki je score: " + score);

        Intent intent = getIntent();
        score = intent.getStringExtra("score");
        lost = intent.getStringExtra("lost");

        System.out.println("e evo kolki je score: " + score);

        if (email != "" && score != "" && score != null){
            Map<String, Object> data = new HashMap<>();
            data.put("email", email);
            data.put("score", score);

            CollectionReference collectionRef = db.collection("scoreboard");

            collectionRef.add(data).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                @Override
                public void onSuccess(DocumentReference documentReference) {
                    // Document added successfully
                    String documentId = documentReference.getId();
                    System.out.println("e dodao sam dobro");
                    // You can do something with the documentId if needed
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    // Handle errors here
                    System.out.println("e nisam dodao sam dobro");
                }
            });
        }

        /*FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("scoreboard")
                .orderBy("score", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        StringBuilder stringBuilder = new StringBuilder();

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            // Assuming each document has fields "value1" and "value2"
                            String value1 = document.getString("email");
                            String value2 = document.getString("score");

                            // Append the values to the string
                            stringBuilder.append("email: ").append(value1).append("     ");
                            stringBuilder.append("score: ").append(value2).append("\n");
                        }

                        // Get a reference to your TextView (replace R.id.textView with your TextView's ID)
                        TextView textView = findViewById(R.id.scoreDisplay);

                        // Set the concatenated string as the text of the TextView
                        textView.setText(stringBuilder.toString());
                    }
                });*/

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("scoreboard")
                .orderBy("score", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        ArrayList<String> scoreList = new ArrayList<>();

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String value1 = document.getString("email");
                            String value2 = document.getString("score");

                            // Append the values to the list as a single string
                            String entry = value1 + "        " + value2;
                            scoreList.add(entry);
                        }

                        // Sort the list by "score"
                        Collections.sort(scoreList, new Comparator<String>() {
                            @Override
                            public int compare(String s1, String s2) {
                                // Extract the numeric score values for comparison
                                int score1 = Integer.parseInt(s1.split("        ")[1]);
                                int score2 = Integer.parseInt(s2.split("        ")[1]);

                                // Compare in descending order
                                return Integer.compare(score2, score1);
                            }
                        });

                        // Join the sorted list elements into a single string
                        String sortedScores = TextUtils.join("\n", scoreList);

                        // Get a reference to your TextView (replace R.id.scoreDisplay with your TextView's ID)
                        TextView textView = findViewById(R.id.scoreDisplay);

                        // Set the concatenated and sorted string as the text of the TextView
                        textView.setText(sortedScores);
                    }
                });
    }
}