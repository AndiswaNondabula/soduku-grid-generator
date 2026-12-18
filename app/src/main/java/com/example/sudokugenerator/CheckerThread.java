package com.example.sudokugenerator;

public class CheckerThread extends Thread{
    private final SudokuBatchGenerator manager;

    public CheckerThread(SudokuBatchGenerator manager){
        this.manager = manager;
    }

    @Override
    public void run(){
        while(!isInterrupted() && !manager.isFinished()){
            manager.checkBoard();

            try{
                Thread.sleep(10);
            }catch(InterruptedException e){
                interrupt();
            }
        }
    }
}
