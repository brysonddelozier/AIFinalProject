package SnakeRoyale;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import SnakeRoyale.heuristics.*;
import SnakeRoyale.heuristics.qlearning.QLearningHeuristic;


public class SnakeRoyaleController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    Button startButton;
    @FXML
    Button pauseButton;
    @FXML
    Button resetButton;

    TextField announcement;
    private int countTick;
    private int incrementTracker;
    private double speed = 15.0;

    ArrayList<SnakeView> snakes;
    Food foodView;
    GameStats gameStats;
    TextArea statsArea;

    SnakeView playerSnake;
    SnakeModel playerModel;

    SnakeView player2Snake;
    SnakeModel player2Model;

    SnakeView player3Snake;
    SnakeModel player3Model;

    SnakeView player4Snake;
    SnakeModel player4Model;

    SnakeView player5Snake;
    SnakeModel player5Model;

    SnakeView player6Snake;
    SnakeModel player6Model;

    AIStrategy ai1;
    AIStrategy ai2;
    AIStrategy ai3;
    AIStrategy ai4;
    AIStrategy ai5;
    AIStrategy ai6;
    
    java.util.Map<SnakeView, AIStrategy> aiMap = new java.util.HashMap<>();
    private final Random startRand = new Random();

    Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1.0), event ->{

        runDirections();

        for (SnakeView s: snakes){
            s.moveHead();
            s.moveTail();
            foodView.checkFoodCollision(s, anchorPane);
        }
        
        playerIsDead();


        countTick++;
    }));

    private void runDirections(){

        for (SnakeView s: new java.util.ArrayList<>(snakes)){
            AIStrategy strat = aiMap.get(s);
            if (strat == null) continue;
            SnakeModel model = s.getModel();
            if (model == null) continue;
            Direction d = strat.nextDirection(model, foodView, getOtherSnakes(s));
            model.setDirection(d);
        }
        

    }

    public void setAIStrategyForSnake(SnakeView snake, AIStrategy strategy){
        if (snake == null) return;
        if (strategy == null) aiMap.remove(snake);
        else aiMap.put(snake, strategy);

        if (snake == playerSnake) ai1 = strategy;
        if (snake == player2Snake) ai2 = strategy;
        if (snake == player3Snake) ai3 = strategy;
        if (snake == player4Snake) ai4 = strategy;
        if (snake == player5Snake) ai5 = strategy;
        if (snake == player6Snake) ai6 = strategy;
    }

    public void setAIStrategyForPlayer(int playerId, AIStrategy strategy){
        for (SnakeView sv : snakes){
            if (sv != null && sv.getPlayerId() == playerId){
                setAIStrategyForSnake(sv, strategy);
                return;
            }
        }
    }


    private java.util.List<SnakeView> getOtherSnakes(SnakeView self){
        java.util.List<SnakeView> otherList = new java.util.ArrayList<>();
        if (snakes == null) return otherList;
        for (SnakeView sv : snakes){
            if (sv == null) continue;
            if (sv == self) continue;
            otherList.add(sv);
        }
        return otherList;
    }

    private void setupModelsAndViews(java.util.List<Position> starts){
        playerModel = new SnakeModel(starts.get(0).getX(), starts.get(0).getY());
        player2Model = new SnakeModel(starts.get(1).getX(), starts.get(1).getY());
        player3Model = new SnakeModel(starts.get(2).getX(), starts.get(2).getY());
        player4Model = new SnakeModel(starts.get(3).getX(), starts.get(3).getY());
        player5Model = new SnakeModel(starts.get(4).getX(), starts.get(4).getY());
        player6Model = new SnakeModel(starts.get(5).getX(), starts.get(5).getY());

        playerSnake = new SnakeView(playerModel);
        player2Snake = new SnakeView(player2Model);
        player3Snake = new SnakeView(player3Model);
        player4Snake = new SnakeView(player4Model);
        player5Snake = new SnakeView(player5Model);
        player6Snake = new SnakeView(player6Model);

        foodView = new Food();
        snakes = new ArrayList<>();

        aiMap.clear();
        snakes.add(playerSnake);
        snakes.add(player2Snake);
        snakes.add(player3Snake);
        snakes.add(player4Snake);
        snakes.add(player5Snake);
        snakes.add(player6Snake);

        int pid = 1;
        for (SnakeView sv : snakes) {
            sv.setPlayerId(pid++);
        }
    }

    private void setupGameStats(){
        gameStats = new GameStats();
        gameStats.initPlayers(snakes);
        foodView.setGameStats(gameStats);
    }

    private void addInitialTails(){
        playerSnake.addTail();
        player2Snake.addTail();
        player3Snake.addTail();
        player4Snake.addTail();
        player5Snake.addTail();
        player6Snake.addTail();
    }

    private void setInitialColors(){
        playerSnake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.DARKGREEN);
        player2Snake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.DARKRED);
        player3Snake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.HOTPINK);
        player4Snake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.PURPLE);
        player5Snake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.GOLD);
        player6Snake.changeSnakeColor(Color.LIGHTSEAGREEN, Color.ROYALBLUE);
    }

    private void setupBoardAndFood(){
        anchorPane.getChildren().addAll(snakes);
        anchorPane.setBackground(Background.fill(Color.BLACK));
        anchorPane.getChildren().addAll(foodView);
    }

    private void setupAIStrategies(){
        ai1 = new BFSHeuristic();
        ai2 = new AggressiveHeuristic();
        ai3 = new RandomHeuristic();
        ai4 = new OuroborosHeuristic();
        ai5 = new BalancedHeuristic();
        ai6 = new QLearningHeuristic();

        aiMap.put(playerSnake, ai1);
        aiMap.put(player2Snake, ai2);
        aiMap.put(player3Snake, ai3);
        aiMap.put(player4Snake, ai4);
        aiMap.put(player5Snake, ai5);
        aiMap.put(player6Snake, ai6);

        setAIStrategyForPlayer(1, ai1);
        setAIStrategyForPlayer(2, ai2);
        setAIStrategyForPlayer(3, ai3);
        setAIStrategyForPlayer(4, ai4);
        setAIStrategyForPlayer(5, ai5);
        setAIStrategyForPlayer(6, ai6);
    }

    private void startGameTimeline(){
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void collectOutOfBoundsDead(ArrayList<SnakeView> dead){
        for (SnakeView s : new ArrayList<>(snakes)){
            if (s.checkBoundaries(s.getHead())){
                if (!dead.contains(s)) {
                    dead.add(s);
                    if (gameStats != null) {
                        gameStats.recordLength(s.getPlayerId(), s.getLength());
                        gameStats.recordDeath(s.getPlayerId(), null);
                    }
                }
            }
        }
    }

    private void handleHeadHeadCollisions(ArrayList<SnakeView> dead){
        final double inset = 1.0; 
        for (int i = 0; i < snakes.size(); i++){
            for (int j = i + 1; j < snakes.size(); j++){
                SnakeView a = snakes.get(i);
                SnakeView b = snakes.get(j);
                if (a == null || b == null) continue;
                Rectangle ha = a.getHead();
                Rectangle hb = b.getHead();
                if (ha == null || hb == null) continue;

                Bounds hBoundsA = shrinkBounds(ha.getBoundsInParent(), inset);
                Bounds hBoundsB = shrinkBounds(hb.getBoundsInParent(), inset);

                if (hBoundsA.intersects(hBoundsB)){
                    int outcome = a.getHeadCollisionOutcome(b);
                    if (outcome == -1){
                        if (!dead.contains(a)){
                            int killedLen = a.getLength();
                            dead.add(a);
                            if (gameStats != null) {
                                gameStats.recordLength(a.getPlayerId(), killedLen);
                                gameStats.recordDeath(a.getPlayerId(), b.getPlayerId());
                            }
                            if (!dead.contains(b)){
                                b.addTails(killedLen);

                                if (b == player6Snake && ai6 instanceof QLearningHeuristic) {
                                    ((QLearningHeuristic)ai6).applyKillReward();
                                }
                            }
                        }
                    } else if (outcome == 1){
                        if (!dead.contains(b)){
                            int killedLen = b.getLength();
                            dead.add(b);
                            if (gameStats != null) {
                                gameStats.recordLength(b.getPlayerId(), killedLen);
                                gameStats.recordDeath(b.getPlayerId(), a.getPlayerId());
                            }
                            if (!dead.contains(a)){
                                a.addTails(killedLen);

                                if (a == player6Snake && ai6 instanceof QLearningHeuristic) {
                                    ((QLearningHeuristic)ai6).applyKillReward();
                                }
                            }
                        }
                    } else {

                        if (!dead.contains(a)){
                            int lenA = a.getLength();
                            dead.add(a);
                            if (gameStats != null) {
                                gameStats.recordLength(a.getPlayerId(), lenA);
                                gameStats.recordDeath(a.getPlayerId(), null);
                            }
                        }
                        if (!dead.contains(b)){
                            int lenB = b.getLength();
                            dead.add(b);
                            if (gameStats != null) {
                                gameStats.recordLength(b.getPlayerId(), lenB);
                                gameStats.recordDeath(b.getPlayerId(), null);
                            }
                        }
                    }
                }
            }
        }
    }

    private void handleHeadBodyCollisions(ArrayList<SnakeView> dead){
        final double inset = 1.0; 
        for (SnakeView s1 : new ArrayList<>(snakes)){
            if (dead.contains(s1)) continue; 
            for (SnakeView s2 : snakes){
                if (s1 == s2) continue;
                if (dead.contains(s2)) continue; 
                Rectangle h1 = s1.getHead();
                Rectangle h2 = s2.getHead();
                if (h1 == null) continue;
                Bounds hBounds1 = shrinkBounds(h1.getBoundsInParent(), inset);
                Bounds hBounds2 = h2 != null ? shrinkBounds(h2.getBoundsInParent(), inset) : null;
                if (h2 != null && hBounds1.intersects(hBounds2)) continue; 

                Rectangle collisionHead = new Rectangle(hBounds1.getMinX(), hBounds1.getMinY(), hBounds1.getWidth(), hBounds1.getHeight());
                if (s2.isSnakeCollision(collisionHead)){
                    if (!dead.contains(s1)){
                        int killedLen = s1.getLength();
                        dead.add(s1);
                        if (gameStats != null) {
                            gameStats.recordLength(s1.getPlayerId(), killedLen);
                            gameStats.recordDeath(s1.getPlayerId(), s2.getPlayerId());
                        }
                        if (!dead.contains(s2)){
                            s2.addTails(killedLen);

                            if (s2 == player6Snake && ai6 instanceof QLearningHeuristic) {
                                ((QLearningHeuristic)ai6).applyKillReward();
                            }
                        }
                    }
                }
            }
        }
    }

    private void removeDeadSnakes(ArrayList<SnakeView> dead){
        for (SnakeView d : dead){

            if (d == player6Snake && ai6 instanceof QLearningHeuristic) {
                ((QLearningHeuristic)ai6).applyCollisionPenalty();
            }
            
            d.removeSnake(anchorPane);
            anchorPane.getChildren().remove(d);
            snakes.remove(d);
            if (d == playerSnake) { ai1 = null; playerSnake = null; playerModel = null; }
            if (d == player2Snake) { ai2 = null; player2Snake = null; player2Model = null; }
            if (d == player3Snake) { ai3 = null; player3Snake = null; player3Model = null; }
            if (d == player4Snake) { ai4 = null; player4Snake = null; player4Model = null; }
            if (d == player5Snake) { ai5 = null; player5Snake = null; player5Model = null; }
            if (d == player6Snake) { ai6 = null; player6Snake = null; player6Model = null; }
            aiMap.remove(d);
        }
    }

    private boolean checkForLengthWinnerAndHandle(){
        SnakeView lenWinner = null;
        int lenBest = -1;
        for (SnakeView sv : snakes){
            if (sv == null) continue;
            int ln = sv.getLength();
            if (ln >= GameConfig.WIN_LENGTH && ln > lenBest){
                lenBest = ln;
                lenWinner = sv;
            }
        }
        if (lenWinner != null){
            if (gameStats != null){
                for (SnakeView sv : snakes){
                    if (sv == null) continue;
                    gameStats.recordLength(sv.getPlayerId(), sv.getLength());
                }
                gameStats.assignPlacesByLength(new ArrayList<>(snakes));
                gameStats.recordWinner(lenWinner.getPlayerId());
            }
            timeline.pause();

            if (lenWinner != player6Snake && ai6 instanceof QLearningHeuristic && player6Snake != null) {
                ((QLearningHeuristic)ai6).applyLossPenalty();
            }
            
            winHelper(lenWinner);
            displayStats();
            return true;
        }
        return false;
    }

    public void initialize(){

        countTick = 0;
        incrementTracker = 1;

        timeline.setRate(speed);



        java.util.List<Position> starts = chooseRandomStartPositions(6);
        setupModelsAndViews(starts);


        setupGameStats();

        addInitialTails();

        setInitialColors();

        
        setupBoardAndFood();


        setupAIStrategies();


        startGameTimeline();


    }

    private java.util.List<Position> chooseRandomStartPositions(int count){
        java.util.List<Position> candidates = new java.util.ArrayList<>();
        double margin = 150; 
        double w = GameConfig.MAX_X;
        double h = GameConfig.MAX_Y;


        candidates.add(new Position(w * 0.15, h * 0.15));
        candidates.add(new Position(w * 0.50, h * 0.15));
        candidates.add(new Position(w * 0.85, h * 0.15));

        candidates.add(new Position(w * 0.15, h * 0.50));
        candidates.add(new Position(w * 0.50, h * 0.50));
        candidates.add(new Position(w * 0.85, h * 0.50));

        candidates.add(new Position(w * 0.15, h * 0.85));
        candidates.add(new Position(w * 0.50, h * 0.85));

        Collections.shuffle(candidates, startRand);
        java.util.List<Position> picks = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(count, candidates.size()); i++) picks.add(candidates.get(i));

        return picks;
    }

    public void moveSquareKeyPressed(KeyEvent event){
        if(event.getCode().equals(KeyCode.W) && playerModel.getDirection() != Direction.DOWN){
            playerModel.setDirection(Direction.UP);
        } else if(event.getCode().equals(KeyCode.S) && playerModel.getDirection() != Direction.UP){
            playerModel.setDirection(Direction.DOWN);
        }else if(event.getCode().equals(KeyCode.A) && playerModel.getDirection() != Direction.RIGHT){
            playerModel.setDirection(Direction.LEFT);
        }else if(event.getCode().equals(KeyCode.D) && playerModel.getDirection() != Direction.LEFT){
            playerModel.setDirection(Direction.RIGHT);
        }
        else if(event.getCode().equals(KeyCode.I) && player2Model.getDirection() != Direction.DOWN){
            player2Model.setDirection(Direction.UP);
        } else if(event.getCode().equals(KeyCode.K) && player2Model.getDirection() != Direction.UP){
            player2Model.setDirection(Direction.DOWN);
        }else if(event.getCode().equals(KeyCode.J) && player2Model.getDirection() != Direction.RIGHT){
            player2Model.setDirection(Direction.LEFT);
        }else if(event.getCode().equals(KeyCode.L) && player2Model.getDirection() != Direction.LEFT){
            player2Model.setDirection(Direction.RIGHT);
        }
    }


    

    private void playerIsDead(){

        ArrayList<SnakeView> dead = new ArrayList<>();
        collectOutOfBoundsDead(dead);
        handleHeadHeadCollisions(dead);
        handleHeadBodyCollisions(dead);

        removeDeadSnakes(dead);


        if (checkForLengthWinnerAndHandle()) return;
        if (snakes.size() <= 1){
            if (snakes.size() == 1){
                SnakeView winnerView = snakes.get(0);
                if (gameStats != null) {
                    gameStats.recordLength(winnerView.getPlayerId(), winnerView.getLength());
                    gameStats.recordWinner(winnerView.getPlayerId());
                }
                winHelper(winnerView);
                displayStats();
            } else {

                timeline.pause();
                announcement = new TextField("DRAW!");
                announcement.setVisible(true);
                announcement.setTranslateX((GameConfig.MAX_X / 2) - 75);
                announcement.setTranslateY((GameConfig.MAX_Y / 2) - 25);
                announcement.setEditable(false);
                announcement.setScaleX(5);
                announcement.setScaleY(5);
                anchorPane.getChildren().add(announcement);
            }
        }
    }

    private Bounds shrinkBounds(Bounds b, double inset){
        if (b == null) return b;
        double newMinX = b.getMinX() + inset;
        double newMinY = b.getMinY() + inset;
        double newWidth = Math.max(0, b.getWidth() - (inset * 2));
        double newHeight = Math.max(0, b.getHeight() - (inset * 2));
        return new BoundingBox(newMinX, newMinY, newWidth, newHeight);
    }

    private void displayStats(){
        if (gameStats == null) return;
        String summary = gameStats.getSummary();
        if (statsArea != null){
            anchorPane.getChildren().remove(statsArea);
        }
        statsArea = new TextArea(summary);
        TextArea area = statsArea;
        area.setEditable(false);
        area.setPrefWidth(300);
        area.setPrefHeight(200);
        area.setLayoutX((GameConfig.MAX_X / 2) - 150);
        area.setLayoutY((GameConfig.MAX_Y / 2) + 50);
        anchorPane.getChildren().add(area);
    }

    private void winHelper(SnakeView winnerView){
        timeline.pause();
        int winner = -1;
        if (winnerView != null) winner = winnerView.getPlayerId();
        announcement = new TextField("Player " + (winner > 0 ? winner : 1) + " WINS!!");
        announcement.setVisible(true);
        announcement.setTranslateX((GameConfig.MAX_X / 2) - 75);
        announcement.setTranslateY((GameConfig.MAX_Y / 2) - 25);
        announcement.setEditable(false);
        announcement.setScaleX(5);
        announcement.setScaleY(5);
        anchorPane.getChildren().add(announcement);
    }



    @FXML
    void start(){timeline.play();}
    @FXML
    void pause(){timeline.pause();}

    @FXML
    void reset(){

        if (ai6 instanceof QLearningHeuristic) {
            ((QLearningHeuristic)ai6).saveQTable();
        }
        
        timeline.pause();

        timeline.setRate(speed);
        if (announcement != null) {
            announcement.setVisible(false);
            announcement.clear();
            anchorPane.getChildren().remove(announcement);
        }

        anchorPane.getChildren().removeAll(snakes);
        anchorPane.getChildren().removeAll(foodView);
        anchorPane.getChildren().remove(announcement);
        if (statsArea != null){
            anchorPane.getChildren().remove(statsArea);
            statsArea = null;
        }



        snakes.clear();

        ai1 = ai2 = ai3 = ai4 = ai5 = ai6 = null;
        aiMap.clear();
        playerSnake = player2Snake = player3Snake = player4Snake = player5Snake = player6Snake = null;
        playerModel = player2Model = player3Model = player4Model = player5Model = player6Model = null;

        initialize();

    }


    public void incrementRate(){
        speed += 0.25;
        timeline.setRate(speed);
    }

    public void shouldIncrement(){
        if ((countTick / 10) > incrementTracker && speed < 5.25){
            incrementTracker += 1;
            incrementRate();
        }
    }




}
