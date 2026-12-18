package com.example.sudokugenerator;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.stream.IntStream;

public class MainActivity extends AppCompatActivity {
    private GridLayout sudokuGrid;
    private TextView tvInvalidBoxes;
    private Button btnGenerate;
    private Button btnTask2;
    private TextView tvTask2Status;
    private TextView tvTask2Progress;
    private TextView tvTask2Percent;
    private ProgressBar task2ProgressBar;

    private SudokuBatchGenerator batchGenerator;

    private final Handler progressHandler =
            new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        sudokuGrid = findViewById(R.id.sudokuGrid);
        tvInvalidBoxes = findViewById(R.id.tvInvalidBoxes);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnTask2 = findViewById(R.id.btnTask2);
        tvTask2Status = findViewById(R.id.tvTask2Status);
        tvTask2Progress = findViewById(R.id.tvTask2Progress);
        tvTask2Percent = findViewById(R.id.tvTask2Percent);
        task2ProgressBar = findViewById(R.id.task2ProgressBar);


        btnGenerate.setOnClickListener(v -> {
            generateAndDisplay();
        });

        btnTask2.setOnClickListener(v -> {
           startTask2();});
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event){
        if(keyCode == KeyEvent.KEYCODE_VOLUME_UP){
            generateAndDisplay();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void startTask2() {

        btnTask2.setEnabled(false);

        tvTask2Status.setText("Status: Generating...");
        tvTask2Progress.setText("Solutions saved: 0 / 10,000");
        tvTask2Percent.setText("0%");
        task2ProgressBar.setProgress(0);

        batchGenerator = new SudokuBatchGenerator(MainActivity.this);
        batchGenerator.startGeneration();

        progressHandler.post(progressRunnable);
    }

    private void generateAndDisplay() {
        SudokuGenerator generator = new SudokuGenerator();
        SudokuGrid grid = generator.generateSudoku();
        displayGrid(grid);
        long invalidBoxes = countInvalidBoxes(grid);
        tvInvalidBoxes.setText("Invalid boxes: " + invalidBoxes);
    }

    private long countInvalidBoxes(SudokuGrid grid) {
        return IntStream.range(0, 81).filter(index ->{
            int row = index/9;
            int col = index%9;
            int value = grid.getValue(row,col);
            return !grid.isValid(row,col,value);
        }).count();
    }

    private final Runnable progressRunnable = new Runnable() {

        @Override
        public void run() {

            if (batchGenerator == null) {
                return;
            }
            int saved = batchGenerator.getSavedCount();
            int percentage = (saved * 100) / 10000;
            tvTask2Progress.setText("Solutions saved: " + saved + " / 10,000");
            task2ProgressBar.setProgress(saved);
            tvTask2Percent.setText(percentage + "%");

            if (saved >= 10000) {

                tvTask2Status.setText("Status: COMPLETE");

                tvTask2Percent.setText("100%");
                task2ProgressBar.setProgress(10000);
                btnTask2.setEnabled(true);

            } else {

                progressHandler.postDelayed(this, 500);
            }
        }
    };

    private void displayGrid(SudokuGrid grid) {
        sudokuGrid.removeAllViews();
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                TextView cell = new TextView(this);
                int value = grid.getValue(i,j);

                cell.setText(String.valueOf(value));
                cell.setTextSize(24);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(Color.BLACK);
                cell.setBackgroundResource(R.drawable.sudoku_cell);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();

                params.width = 0;
                params.height = 0;

                params.columnSpec = GridLayout.spec(j, 1, 1f);
                params.rowSpec = GridLayout.spec(i, 1, 1f);

                cell.setLayoutParams(params);
                sudokuGrid.addView(cell);

            }
        }
    }
}