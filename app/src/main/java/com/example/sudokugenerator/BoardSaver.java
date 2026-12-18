package com.example.sudokugenerator;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class BoardSaver {
    private final Context context;
    public BoardSaver(Context context){
        this.context = context.getApplicationContext();
    }

    public void save(String board, int number){
        String filename = number + ".txt";

        File directory = new File(context.getFilesDir(), "SudokuBoards");

        if(!directory.exists()){
            boolean created = directory.mkdirs();
            Log.d("SUDOKU_SAVE", "Folder created: " + created);
        }

        File file = new File(directory, filename);

        try(FileOutputStream output = new FileOutputStream(file)){
            StringBuilder formattedBoard = new StringBuilder();

            for(int i=0; i<9; i++){
                for(int j=0; j<9; j++){
                    int index = i*9 +j;
                    formattedBoard.append(board.charAt(index));
                    if(j<8){
                        formattedBoard.append(" | ");
                    }
                }

                formattedBoard.append("\n");

                if(i<8){
                    formattedBoard.append("------+-------+------\n");
                }
            }

            output.write(formattedBoard.toString().getBytes());
            Log.d("SUDOKU_SAVE", "Board saved to: " + file.getAbsolutePath());
        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
