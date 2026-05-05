package com.ddz.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏房间 - 保存一局游戏的所有状态
 */
public class GameRoom {

    // ========== 游戏阶段 ==========
    // WAITING: 等待开始
    // DEALING: 发牌动画中
    // BIDDING: 叫地主阶段
    // PLAYING: 出牌阶段
    // FINISHED: 游戏结束
    public enum Phase { WAITING, DEALING, BIDDING, PLAYING, FINISHED }

    private Phase phase;                       // 当前阶段
    private List<Player> players;              // 三个玩家
    private List<Card> dizhuCards;             // 底牌（3张）
    private int landlordIndex;                 // 地主是哪个玩家（0/1/2），-1表示还没选出
    private int currentPlayerIndex;            // 当前轮到哪个玩家出牌

    // 叫地主相关
    private int currentBidderIndex;            // 当前叫分的玩家
    private int highestBid;                    // 最高叫分（1/2/3分）
    private int highestBidder;                 // 叫最高分的玩家
    private int bidCount;                      // 已经叫过几次了（最多3次）
    private String bidLog;                     // 叫分记录

    // 出牌相关
    private List<Card> lastPlayedCards;        // 上一手出的牌
    private int lastPlayedBy;                  // 上一手是谁出的（-1表示没人出过）
    private String lastPlayedType;             // 上一手的牌型名称
    private int passCount;                     // 连续不出的次数（2次不出则新一轮）
    private String gameLog;                    // 游戏日志

    // 胜负
    private String winner;                     // 赢家名称

    public GameRoom() {
        this.phase = Phase.WAITING;
        this.players = new ArrayList<>();
        this.dizhuCards = new ArrayList<>();
        this.landlordIndex = -1;
        this.highestBid = 0;
        this.highestBidder = -1;
        this.lastPlayedCards = new ArrayList<>();
        this.lastPlayedBy = -1;
        this.passCount = 0;
        this.gameLog = "";
        this.bidLog = "";
        this.winner = "";
    }

    // ========== getter/setter ==========

    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }
    public List<Player> getPlayers() { return players; }
    public List<Card> getDizhuCards() { return dizhuCards; }
    public int getLandlordIndex() { return landlordIndex; }
    public void setLandlordIndex(int landlordIndex) { this.landlordIndex = landlordIndex; }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }
    public int getCurrentBidderIndex() { return currentBidderIndex; }
    public void setCurrentBidderIndex(int currentBidderIndex) { this.currentBidderIndex = currentBidderIndex; }
    public int getHighestBid() { return highestBid; }
    public void setHighestBid(int highestBid) { this.highestBid = highestBid; }
    public int getHighestBidder() { return highestBidder; }
    public void setHighestBidder(int highestBidder) { this.highestBidder = highestBidder; }
    public int getBidCount() { return bidCount; }
    public void setBidCount(int bidCount) { this.bidCount = bidCount; }
    public String getBidLog() { return bidLog; }
    public void setBidLog(String bidLog) { this.bidLog = bidLog; }
    public List<Card> getLastPlayedCards() { return lastPlayedCards; }
    public void setLastPlayedCards(List<Card> lastPlayedCards) { this.lastPlayedCards = lastPlayedCards; }
    public int getLastPlayedBy() { return lastPlayedBy; }
    public void setLastPlayedBy(int lastPlayedBy) { this.lastPlayedBy = lastPlayedBy; }
    public String getLastPlayedType() { return lastPlayedType; }
    public void setLastPlayedType(String lastPlayedType) { this.lastPlayedType = lastPlayedType; }
    public int getPassCount() { return passCount; }
    public void setPassCount(int passCount) { this.passCount = passCount; }
    public String getGameLog() { return gameLog; }
    public void setGameLog(String gameLog) { this.gameLog = gameLog; }
    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }
}
