package com.example.sudokugenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

public class SudokuGenerator {
    private SudokuGrid grid;
    private ArrayList<ArrayList<HashSet<Integer>>> possibilities;
    private Random random;

    public SudokuGenerator() {
        grid = new SudokuGrid();
        possibilities = new ArrayList<>();
        random = new Random();
    }

    private void generatePossibilities() {
        possibilities.clear();

        for (int i = 0; i < 9; i++) {
            possibilities.add(new ArrayList<>());

            for (int j = 0; j < 9; j++) {
                HashSet<Integer> values = new HashSet<>();

                for(int value=1; value<=9; value++){
                    values.add(value);
                }
                possibilities.get(i).add(values);
            }
        }
    }

    private int[] findLowestEntropyBox(){

        int lowestEntropy = Integer.MAX_VALUE;
        ArrayList<int[]> lowestBoxes = new ArrayList<>();


        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (grid.getValue(i, j) == 0) {
                    int entropy = possibilities.get(i).get(j).size();

                    if (entropy < lowestEntropy) {
                        lowestEntropy = entropy;
                        lowestBoxes.clear();
                        lowestBoxes.add(new int[]{i,j});
                    }else if(entropy == lowestEntropy){
                        lowestBoxes.add(new int[]{i,j});
                    }
                }
            }
        }
        return lowestBoxes.get(random.nextInt(lowestBoxes.size()));

    }

    private int chooseRandomValue(int row, int col){

        ArrayList<Integer> possibleValues = possibilities.get(row).get(col).stream().collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        return possibleValues.get(random.nextInt(possibleValues.size()));
    }

    private void propagateValue(int row, int col, int value){
        for(int i=0; i<9; i++){
            if(i!= col){
                possibilities.get(row).get(i).remove(value);
            }
        }

        for(int i =0; i<9; i++){
            if(i!=row){
                possibilities.get(i).get(col).remove(value);
            }
        }

        int subgridRow = row - row % 3;
        int subgridCol = col - col % 3;

        for(int i = subgridRow; i<subgridRow+3; i++){
            for(int j=subgridCol; j<subgridCol+3; j++){
                if((i!=row || j!=col)){
                    possibilities.get(i).get(j).remove(value);
                }
            }

        }
    }

    private boolean hasContradictions(){
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                if(grid.getValue(i,j)==0 && possibilities.get(i).get(j).isEmpty()){
                    return true;
                }
            }
        }
        return false;
    }

    public SudokuGrid generateSudoku() {
        boolean completed = false;

        while(!completed){
            grid.clearGrid();
            generatePossibilities();

            boolean failed = false;

            for(int count = 0; count<81; count++){
                int[] box = findLowestEntropyBox();
                int row = box[0];
                int col = box[1];

                int value = chooseRandomValue(row,col);

                grid.setValue(row,col,value);

                possibilities.get(row).get(col).clear();
                possibilities.get(row).get(col).add(value);

                propagateValue(row,col,value);

                if(hasContradictions()){
                    failed = true;
                    break;
                }
            }

            if(!failed && !hasContradictions()){
                completed = true;
            }
        }

        return grid;
    }
}
