package SnakeRoyale.heuristics.qlearning;

import java.util.Random;
import java.io.*;


public class SnakeQTable {
    
    private double[][] qValues; 
    private int[][] visitCounts; 
    private int lastState;
    private int lastAction;

    private double discount = 0.9;      
    private double rateConstant = 2.0;  
    private int targetVisits = 5;       
    private Random rnd = new Random();

    private static final int NUM_STATES = 32;  
    private static final int NUM_ACTIONS = 4;  
    
    public SnakeQTable() {
        this.qValues = new double[NUM_STATES][NUM_ACTIONS];
        this.visitCounts = new int[NUM_STATES][NUM_ACTIONS];
        this.lastState = 0;
        this.lastAction = 0;

    }
    
    
    public double getLearningRate(int state, int action) {
        return 1.0 / (1.0 + (visitCounts[state][action] / rateConstant));
    }
    
    
    public int getBestAction(int state) {
        double highestQValue = Double.NEGATIVE_INFINITY;
        int bestAction = 0;
        for (int a = 0; a < NUM_ACTIONS; a++) {
            if (qValues[state][a] > highestQValue) {
                highestQValue = qValues[state][a];
                bestAction = a;
            }
        }
        return bestAction;
    }
    
    
    public boolean isExploring(int state) {
        for (int a = 0; a < NUM_ACTIONS; a++) {
            if (visitCounts[state][a] < targetVisits) {
                return true;
            }
        }
        return false;
    }
    
    
    public int getLeastVisitedAction(int state) {
        int minVisits = Integer.MAX_VALUE;
        int leastVisitedAction = 0;
        for (int a = 0; a < NUM_ACTIONS; a++) {
            if (visitCounts[state][a] < minVisits) {
                minVisits = visitCounts[state][a];
                leastVisitedAction = a;
            }
        }
        return leastVisitedAction;
    }
    
    
    public int senseActLearn(int newState, double reward) {

        double learningRate = getLearningRate(lastState, lastAction);
        double maxQNextState = qValues[newState][getBestAction(newState)];
        double qUpdate = (1.0 - learningRate) * qValues[lastState][lastAction] + 
                         learningRate * (reward + discount * maxQNextState);
        
        qValues[lastState][lastAction] = qUpdate;
        visitCounts[lastState][lastAction]++;

        int nextAction;
        if (isExploring(newState)) {
            nextAction = getLeastVisitedAction(newState);
        } else {
            nextAction = getBestAction(newState);
        }
        
        lastState = newState;
        lastAction = nextAction;
        return nextAction;
    }
    
    public int getLastState() { return lastState; }
    public int getLastAction() { return lastAction; }
    public void setLastAction(int action) { this.lastAction = action; }
    public double getQValue(int state, int action) { return qValues[state][action]; }
    
    
    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {

            writer.println("QTABLE_V1");
            writer.println(lastState + "," + lastAction);

            for (int s = 0; s < NUM_STATES; s++) {
                for (int a = 0; a < NUM_ACTIONS; a++) {
                    writer.print(qValues[s][a]);
                    if (a < NUM_ACTIONS - 1) writer.print(",");
                }
                writer.println();
            }

            for (int s = 0; s < NUM_STATES; s++) {
                for (int a = 0; a < NUM_ACTIONS; a++) {
                    writer.print(visitCounts[s][a]);
                    if (a < NUM_ACTIONS - 1) writer.print(",");
                }
                writer.println();
            }
        } catch (IOException e) {
            System.err.println("Failed to save Q-table: " + e.getMessage());
        }
    }
    
    
    public boolean loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) return false;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {

            String version = reader.readLine();
            if (!"QTABLE_V1".equals(version)) return false;
            
            String[] lastVals = reader.readLine().split(",");
            lastState = Integer.parseInt(lastVals[0]);
            lastAction = Integer.parseInt(lastVals[1]);

            for (int s = 0; s < NUM_STATES; s++) {
                String[] values = reader.readLine().split(",");
                for (int a = 0; a < NUM_ACTIONS; a++) {
                    qValues[s][a] = Double.parseDouble(values[a]);
                }
            }

            for (int s = 0; s < NUM_STATES; s++) {
                String[] values = reader.readLine().split(",");
                for (int a = 0; a < NUM_ACTIONS; a++) {
                    visitCounts[s][a] = Integer.parseInt(values[a]);
                }
            }
            
            return true;
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load Q-table: " + e.getMessage());
            return false;
        }
    }
}
