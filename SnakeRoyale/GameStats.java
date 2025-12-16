package SnakeRoyale;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameStats {

    public static class Stats {
        public final int playerId;
        public int foodEaten = 0;
        public int kills = 0;
        public int place = -1;
        public int length = 0;

        public Stats(int playerId){
            this.playerId = playerId;
        }

        public String summaryLine(){
            return "Player " + playerId + " - Place: " + (place > 0 ? place : "?") + ", Food: " + foodEaten + ", Kills: " + kills + ", Length: " + length;
        }
    }

    private final Map<Integer, Stats> stats = new HashMap<>();
    private final List<Integer> deathOrder = new ArrayList<>();
    private int initialCount = 0;

    public GameStats(){ }

    public void initPlayers(java.util.List<SnakeView> snakes){
        stats.clear();
        deathOrder.clear();
        initialCount = snakes != null ? snakes.size() : 0;
        if (snakes == null) return;
        for (SnakeView sv : snakes){
            if (sv == null) continue;
            stats.put(sv.getPlayerId(), new Stats(sv.getPlayerId()));

            Stats s = stats.get(sv.getPlayerId());
            if (s != null) s.length = sv.getLength();
        }
    }

    public void recordFoodEaten(int playerId){
        Stats s = stats.get(playerId);
        if (s == null) return;
        s.foodEaten += 1;
    }

    public void recordKill(int killerId){
        if (killerId <= 0) return;
        Stats s = stats.get(killerId);
        if (s == null) return;
        s.kills += 1;
    }

    public void recordDeath(int playerId, Integer killerId){
        if (playerId <= 0) return;
        if (!deathOrder.contains(playerId)){
            deathOrder.add(playerId);
        }
        if (killerId != null && killerId > 0){
            recordKill(killerId);
        }

        Stats s = stats.get(playerId);
        if (s != null){
            s.place = initialCount - (deathOrder.indexOf(playerId));
        }
    }

    public void recordLength(int playerId, int length){
        if (playerId <= 0) return;
        Stats s = stats.get(playerId);
        if (s == null) return;
        s.length = length;
    }

    public void recordWinner(int playerId){

        Stats s = stats.get(playerId);
        if (s != null) s.place = 1;

        for (Map.Entry<Integer, Stats> e : stats.entrySet()){
            Stats st = e.getValue();
            if (st.place <= 0){
                int idx = deathOrder.indexOf(st.playerId);
                if (idx >= 0){
                    st.place = initialCount - idx;
                } else {

                    st.place = 1;
                }
            }
        }
    }

    public void assignPlacesByLength(java.util.List<SnakeView> aliveSnakes){
        if (aliveSnakes == null) return;

        java.util.List<Stats> aliveStats = new ArrayList<>();
        for (SnakeView sv : aliveSnakes){
            if (sv == null) continue;
            Stats st = stats.get(sv.getPlayerId());
            if (st != null) aliveStats.add(st);
        }
        aliveStats.sort((a,b) -> Integer.compare(b.length, a.length));
        int place = 1;
        for (Stats s : aliveStats){
            s.place = place++;
        }
    }

    public java.util.List<Stats> getAllStats(){
        java.util.List<Stats> out = new ArrayList<>();

        out.addAll(stats.values());
        out.sort((a,b) -> Integer.compare(a.place, b.place));
        return out;
    }

    public java.util.List<Stats> getStatsByPlayerId(){
        java.util.List<Stats> out = new ArrayList<>();

        out.addAll(stats.values());
        out.sort((a,b) -> Integer.compare(a.playerId, b.playerId));
        return out;
    }

    public String getSummary(){
        StringBuilder sb = new StringBuilder();
        for (Stats s : getStatsByPlayerId()){
            sb.append(s.summaryLine()).append("\n");
        }
        return sb.toString();
    }
}
