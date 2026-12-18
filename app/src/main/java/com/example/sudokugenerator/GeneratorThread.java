package com.example.sudokugenerator;

public class GeneratorThread extends Thread{
    private final SudokuBatchGenerator manager;

    public GeneratorThread(SudokuBatchGenerator manager){
        this.manager = manager;
    }

    @Override
    public void run(){
        while(!isInterrupted() && !manager.isFinished()){
            manager.generateBoard();
        }
    }
}
