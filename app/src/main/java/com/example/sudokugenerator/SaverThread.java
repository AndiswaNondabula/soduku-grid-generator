package com.example.sudokugenerator;

public class SaverThread extends Thread{
    private SudokuBatchGenerator manager;
    private BoardSaver saver;

    public SaverThread(SudokuBatchGenerator manager, BoardSaver saver){
        this.manager = manager;
        this.saver = saver;
    }

    @Override
    public void run(){
        while(!isInterrupted() && !manager.isFinished()){
            manager.saveNextBoard(saver);

            try{
                Thread.sleep(10);
            }catch(InterruptedException e){
                interrupt();
            }
        }
    }
}
