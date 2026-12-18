package com.example.sudokugenerator;

import java.util.ArrayList;
import java.util.Collections;

public class BoardTransformer {
    public static String rotate90(String board){
        StringBuilder rotated = new StringBuilder(81);
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                int oldRow = 8-j;
                int oldCol = i;

                int index = oldRow *9 + oldCol;
                rotated.append(board.charAt(index));
            }
        }
        return rotated.toString();
    }

    public static String rotate180(String board){
        return rotate90(rotate90(board));
    }

    public static String rotate270(String board){
        return rotate90(rotate180(board));
    }

    public static String mirror(String board){
        StringBuilder mirrored = new StringBuilder(81);
        for(int i=0; i<9; i++){
            for(int j=8; j>= 0; j--){
                int index = i*9 + j;
                mirrored.append(board.charAt(index));
            }
        }

        return mirrored.toString();
    }

    public static String canonicalForm(String board){
        ArrayList<String> versions = new ArrayList<>();

        versions.add(board);
        versions.add(rotate90(board));
        versions.add(rotate180(board));
        versions.add(rotate270(board));

        versions.add(mirror(board));
        versions.add(rotate90(mirror(board)));
        versions.add(rotate180(mirror(board)));
        versions.add(rotate270(mirror(board)));

        return Collections.min(versions);
    }
}
