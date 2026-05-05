package com.ddz.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 一个玩家
 */
public class Player {

    private int id;                  // 玩家编号：0=你，1=电脑A，2=电脑B
    private String name;             // 玩家名称
    private List<Card> hand;         // 手牌
    private boolean isLandlord;      // 是否是地主
    private boolean isHuman;         // 是否是人类玩家

    public Player(int id, String name, boolean isHuman) {
        this.id = id;
        this.name = name;
        this.hand = new ArrayList<>();
        this.isLandlord = false;
        this.isHuman = isHuman;
    }

    /** 按点数从小到大排序手牌 */
    public void sortHand() {
        hand.sort((a, b) -> a.getRank() - b.getRank());
    }

    /** 从手牌中移除指定编号的牌 */
    public void removeCards(List<Integer> cardIds) {
        hand.removeIf(card -> cardIds.contains(card.getId()));
    }

    // ========== getter/setter ==========

    public int getId() { return id; }
    public String getName() { return name; }
    public List<Card> getHand() { return hand; }
    public void setHand(List<Card> hand) { this.hand = hand; }
    public boolean isLandlord() { return isLandlord; }
    public void setLandlord(boolean landlord) { isLandlord = landlord; }
    public boolean isHuman() { return isHuman; }
}
