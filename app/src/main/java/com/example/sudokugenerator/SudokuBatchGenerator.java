package com.example.sudokugenerator;

import android.content.Context;

import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class SudokuBatchGenerator {
    private static final int TARGET_BOARDS = 10000;
    private static Set<String> generatedBoards =  ConcurrentHashMap.newKeySet();
    private static AtomicInteger fileCounter = new AtomicInteger(0);
    private final BlockingQueue<String> boardsToCheck = new ArrayBlockingQueue<>(500);
    private final BlockingQueue<String> boardsToSave = new ArrayBlockingQueue<>(500);
    private final Context context;

    public SudokuBatchGenerator(Context context){
        this.context = context.getApplicationContext();
    }
    public void startGeneration(){

        BoardSaver saver = new BoardSaver(context);
        GeneratorThread generator1 = new GeneratorThread(this);
        GeneratorThread generator2 = new GeneratorThread(this);
        GeneratorThread generator3 = new GeneratorThread(this);
        GeneratorThread generator4 = new GeneratorThread(this);

        CheckerThread checker1 = new CheckerThread(this);
        CheckerThread checker2 = new CheckerThread(this);
        CheckerThread checker3 = new CheckerThread(this);
        CheckerThread checker4 = new CheckerThread(this);

        SaverThread saverThread = new SaverThread(this, saver);

        generator1.start();
        generator2.start();
        generator3.start();
        generator4.start();

        checker1.start();
        checker2.start();
        checker3.start();
        checker4.start();

        saverThread.start();

    }



    public void generateBoard(){
        SudokuGenerator generator = new SudokuGenerator();
        SudokuGrid grid = generator.generateSudoku();
        String board = boardToString(grid);

        try{
            boardsToCheck.put(board);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    private String boardToString(SudokuGrid grid){
        StringBuilder result = new StringBuilder(81);
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                result.append(grid.getValue(i,j));
            }
        }
        return result.toString();
    }

    public void checkBoard(){
       try{
           String board = boardsToCheck.poll(100, TimeUnit.MILLISECONDS);

           if(board==null)return;

           String canonical = BoardTransformer.canonicalForm(board);

           if(generatedBoards.add(canonical)){
               boardsToSave.put(board);
           }
       }catch(InterruptedException e){
           Thread.currentThread().interrupt();
       }
    }

    public int getSavedCount(){
        return fileCounter.get();
    }

    public boolean isFinished() {
        return fileCounter.get() >= TARGET_BOARDS;
    }

    public void saveNextBoard(BoardSaver saver) {
        try{
            if(isFinished()) return;

            String board = boardsToSave.poll(100, TimeUnit.MILLISECONDS);

            if(board==null) return;

            if(fileCounter.get() >=TARGET_BOARDS){
                return;
            }

            int num = fileCounter.getAndIncrement();
            saver.save(board, num);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
