package com.example.sudokugenerator;

import java.util.ArrayList;

public class SudokuGrid {
    private ArrayList<ArrayList<Integer>> grid;

    public SudokuGrid() {
        grid = new ArrayList<>();
        for (int i = 0; i < 9; i++) {

            grid.add(new ArrayList<>());

            for (int j = 0; j < 9; j++) {
                grid.get(i).add(0);
            }
        }
    }

    public int getValue(int row, int col){
        return grid.get(row).get(col);
    }

    public void setValue(int row, int col,int value){
        grid.get(row).set(col,value);
    }

    public void clearGrid(){
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                setValue(i,j,0);
            }
        }
    }

    public ArrayList<String> checkValidity(int row, int col, int value){
        ArrayList<String> conflicts = new ArrayList<>();
        for(int i =0; i<9;i++){
            if(i!=col && grid.get(row).get(i) == value){
                if(!conflicts.contains("ROW")){
                    conflicts.add("ROW");
                }
            }
        }

        for(int i=0; i<9; i++){
            if(i!=row && grid.get(i).get(col) == value){
                if(!conflicts.contains("COLUMN")){
                    conflicts.add("COLUMN");
                }
            }
        }

        int subgridRow = row - row % 3;
        int subgridCol = col - col % 3;

        for(int i= subgridRow; i<subgridRow+3; i++){
            for(int j = subgridCol; j<subgridCol + 3; j++){
                if((i!=row|| j!=col) && grid.get(i).get(j) == value){
                    if(!conflicts.contains("BLOCK")){
                        conflicts.add("BLOCK");
                    }
                }
            }
        }
        return conflicts;
    }

    public boolean isValid(int row, int col, int value) {
        return checkValidity(row, col, value).isEmpty();
    }
}
