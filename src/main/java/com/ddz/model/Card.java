package com.ddz.model;

/**
 * 一张扑克牌
 *
 * 编号规则（共54张牌）：
 *   编号 0~12：黑桃 3,4,5,6,7,8,9,10,J,Q,K,A,2
 *   编号 13~25：红桃 3,4,5,6,7,8,9,10,J,Q,K,A,2
 *   编号 26~38：梅花 3,4,5,6,7,8,9,10,J,Q,K,A,2
 *   编号 39~51：方块 3,4,5,6,7,8,9,10,J,Q,K,A,2
 *   编号 52：小王    编号 53：大王
 *
 * 大小顺序：3 < 4 < 5 < ... < K < A < 2 < 小王 < 大王
 */
public class Card {

    private int id;       // 牌的编号 0~53
    private int rank;     // 点数 0~14（0=3, 1=4, ..., 8=J, 9=Q, 10=K, 11=A, 12=2, 13=小王, 14=大王）
    private int suit;     // 花色 0=♠ 1=♥ 2=♣ 3=♦ 4=王

    // 所有点数的显示文字
    private static final String[] RANK_NAMES = {
        "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A", "2", "小王", "大王"
    };

    // 花色符号
    private static final String[] SUIT_SYMBOLS = {"♠", "♥", "♣", "♦", ""};

    public Card(int id) {
        this.id = id;
        if (id < 52) {
            // 普通牌
            this.rank = id % 13;     // 0~12 对应 3~2
            this.suit = id / 13;     // 0~3 对应四种花色
        } else if (id == 52) {
            // 小王
            this.rank = 13;
            this.suit = 4;
        } else {
            // 大王
            this.rank = 14;
            this.suit = 4;
        }
    }

    /** 点数名称，如 "3", "J", "A", "2", "小王" */
    public String getRankName() {
        return RANK_NAMES[rank];
    }

    /** 花色符号，如 "♠", "♥" */
    public String getSuitSymbol() {
        return SUIT_SYMBOLS[suit];
    }

    /** 显示名称，如 "♠3", "♥A", "小王" */
    public String getDisplayName() {
        if (rank >= 13) {
            return RANK_NAMES[rank]; // 小王、大王不显示花色
        }
        return SUIT_SYMBOLS[suit] + RANK_NAMES[rank];
    }

    /** 是否是红色花色（红桃♥、方块♦、大王） */
    public boolean isRed() {
        return suit == 1 || suit == 3 || id == 53;
    }

    // ========== getter/setter ==========

    public int getId() { return id; }
    public int getRank() { return rank; }
    public int getSuit() { return suit; }
}
