package com.ddz.service;

import com.ddz.model.Card;
import com.ddz.model.GameRoom;
import com.ddz.model.Player;
import com.ddz.model.GameRoom.Phase;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 斗地主游戏服务 - 包含所有游戏核心逻辑
 * 牌型支持：单张、对子、三条、三带一、顺子、炸弹、火箭
 */
@Service
public class GameService {

    private GameRoom room;

    // ======================== 开始新游戏 ========================

    public GameRoom startNewGame() {
        room = new GameRoom();

        room.getPlayers().add(new Player(0, "你", true));
        room.getPlayers().add(new Player(1, "电脑A", false));
        room.getPlayers().add(new Player(2, "电脑B", false));

        // 创建54张牌并洗牌
        List<Card> deck = new ArrayList<>();
        for (int i = 0; i < 54; i++) {
            deck.add(new Card(i));
        }
        Collections.shuffle(deck);

        // 发牌：每人17张，剩3张当底牌
        for (int i = 0; i < 51; i++) {
            room.getPlayers().get(i % 3).getHand().add(deck.get(i));
        }
        for (int i = 51; i < 54; i++) {
            room.getDizhuCards().add(deck.get(i));
        }

        for (Player p : room.getPlayers()) {
            p.sortHand();
        }

        room.setCurrentBidderIndex(new Random().nextInt(3));
        room.setPhase(Phase.BIDDING);
        room.setGameLog("游戏开始！发牌完毕。请叫分（1-3分）。\n");

        if (!room.getPlayers().get(room.getCurrentBidderIndex()).isHuman()) {
            computerBid();
        }

        return room;
    }

    // ======================== 叫地主 ========================

    public GameRoom humanBid(int bid) {
        int idx = room.getCurrentBidderIndex();
        Player player = room.getPlayers().get(idx);

        String log = player.getName() + (bid == 0 ? " 不叫" : " 叫" + bid + "分") + "\n";
        room.setGameLog(room.getGameLog() + log);
        room.setBidLog(room.getBidLog() + log);

        if (bid > room.getHighestBid()) {
            room.setHighestBid(bid);
            room.setHighestBidder(idx);
        }
        room.setBidCount(room.getBidCount() + 1);

        if (bid == 3) {
            becomeLandlord(idx);
            return room;
        }

        if (room.getBidCount() >= 3) {
            if (room.getHighestBidder() == -1) {
                room.setGameLog(room.getGameLog() + "没人叫地主，重新发牌！\n");
                return startNewGame();
            }
            becomeLandlord(room.getHighestBidder());
            return room;
        }

        room.setCurrentBidderIndex((idx + 1) % 3);
        if (!room.getPlayers().get(room.getCurrentBidderIndex()).isHuman()) {
            computerBid();
        }

        return room;
    }

    private void computerBid() {
        while (room.getPhase() == Phase.BIDDING) {
            int idx = room.getCurrentBidderIndex();
            Player player = room.getPlayers().get(idx);

            int bid = computerDecideBid(player);

            String log = player.getName() + (bid == 0 ? " 不叫" : " 叫" + bid + "分") + "\n";
            room.setGameLog(room.getGameLog() + log);
            room.setBidLog(room.getBidLog() + log);

            if (bid > room.getHighestBid()) {
                room.setHighestBid(bid);
                room.setHighestBidder(idx);
            }
            room.setBidCount(room.getBidCount() + 1);

            if (bid == 3) {
                becomeLandlord(idx);
                return;
            }

            if (room.getBidCount() >= 3) {
                if (room.getHighestBidder() == -1) {
                    room.setGameLog(room.getGameLog() + "没人叫地主，重新发牌！\n");
                    startNewGame();
                    return;
                }
                becomeLandlord(room.getHighestBidder());
                return;
            }

            room.setCurrentBidderIndex((idx + 1) % 3);
            if (room.getPlayers().get(room.getCurrentBidderIndex()).isHuman()) {
                return;
            }
        }
    }

    private int computerDecideBid(Player player) {
        int score = 0;
        for (Card c : player.getHand()) {
            if (c.getRank() == 14) score += 6;
            else if (c.getRank() == 13) score += 5;
            else if (c.getRank() == 12) score += 3;
            else if (c.getRank() == 11) score += 1;
        }
        if (score >= 8) return 3;
        if (score >= 5) return 2;
        if (score >= 3) return 1;
        return new Random().nextInt(10) < 2 ? 1 : 0;
    }

    private void becomeLandlord(int idx) {
        room.setLandlordIndex(idx);
        Player landlord = room.getPlayers().get(idx);
        landlord.setLandlord(true);
        landlord.getHand().addAll(room.getDizhuCards());
        landlord.sortHand();

        room.setCurrentPlayerIndex(idx);
        room.setPhase(Phase.PLAYING);
        room.setPassCount(0);
        // 地主先出，标记为领导
        room.setLastPlayedBy(-1);

        String log = "\n" + landlord.getName() + " 成为地主！拿了底牌，先出牌。\n";
        room.setGameLog(room.getGameLog() + log);

        if (!room.getPlayers().get(room.getCurrentPlayerIndex()).isHuman()) {
            computerPlay();
        }
    }

    // ======================== 人类出牌 ========================

    public GameRoom humanPlay(List<Integer> cardIds) {
        int idx = room.getCurrentPlayerIndex();
        Player player = room.getPlayers().get(idx);

        // 不出（pass）
        if (cardIds == null || cardIds.isEmpty()) {
            if (isMyLead(idx)) {
                room.setGameLog(room.getGameLog() + "你是最大的，必须出牌！\n");
                return room;
            }
            room.setPassCount(room.getPassCount() + 1);
            room.setGameLog(room.getGameLog() + player.getName() + " 不出\n");

            // 切换到下一个玩家
            nextPlayer();

            // 检查是否该开始新一轮（连续2人不出）
            if (room.getPassCount() >= 2) {
                startNewRound();
            }

            // 如果下一个是电脑，让电脑自动出牌
            if (!room.getPlayers().get(room.getCurrentPlayerIndex()).isHuman()) {
                computerPlay();
            }
            return room;
        }

        // 找到要出的牌
        List<Card> cardsToPlay = findCardsInHand(player, cardIds);

        // 检查牌型
        String type = getHandType(cardsToPlay);
        if (type == null) {
            room.setGameLog(room.getGameLog() + "无效的牌型，请重新选择！\n");
            return room;
        }

        // 如果需要打过上家，检查是否能打过
        if (!isMyLead(idx)) {
            if (!canBeat(cardsToPlay, type, room.getLastPlayedCards(), room.getLastPlayedType())) {
                room.setGameLog(room.getGameLog() + "打不过上家的牌，请重新选择或不出！\n");
                return room;
            }
        }

        // 出牌成功
        doPlay(player, cardsToPlay, cardIds, type, idx);

        // 检查是否赢了
        if (player.getHand().isEmpty()) {
            setWinner(player);
            return room;
        }

        // 切换到下一个玩家
        nextPlayer();

        // 如果下一个是电脑，让电脑自动出牌
        if (!room.getPlayers().get(room.getCurrentPlayerIndex()).isHuman()) {
            computerPlay();
        }
        return room;
    }

    // ======================== 电脑出牌 ========================

    private void computerPlay() {
        while (room.getPhase() == Phase.PLAYING) {
            int idx = room.getCurrentPlayerIndex();
            Player player = room.getPlayers().get(idx);

            List<Card> toPlay;
            if (isMyLead(idx)) {
                toPlay = computerChooseLead(player);
            } else {
                toPlay = computerChooseFollow(player);
            }

            if (toPlay == null) {
                // 不出
                room.setPassCount(room.getPassCount() + 1);
                room.setGameLog(room.getGameLog() + player.getName() + " 不出\n");

                nextPlayer();

                // 检查是否该开始新一轮
                if (room.getPassCount() >= 2) {
                    startNewRound();
                }
            } else {
                // 出牌
                String type = getHandType(toPlay);
                List<Integer> ids = toPlay.stream().map(Card::getId).collect(Collectors.toList());
                doPlay(player, toPlay, ids, type, idx);

                if (player.getHand().isEmpty()) {
                    setWinner(player);
                    return;
                }

                nextPlayer();
            }

            // 如果又轮到人类了，跳出
            if (room.getPlayers().get(room.getCurrentPlayerIndex()).isHuman()) {
                return;
            }
        }
    }

    // ======================== 出牌核心逻辑 ========================

    /** 判断某个玩家当前是否是"领导"（可以出任意牌） */
    private boolean isMyLead(int playerIdx) {
        return room.getLastPlayedBy() == -1 || room.getLastPlayedBy() == playerIdx;
    }

    /** 执行出牌：更新手牌、记录出牌、重置passCount */
    private void doPlay(Player player, List<Card> cards, List<Integer> cardIds, String type, int playerIdx) {
        player.removeCards(cardIds);
        room.setLastPlayedCards(new ArrayList<>(cards));
        room.setLastPlayedBy(playerIdx);
        room.setLastPlayedType(type);
        room.setPassCount(0);

        String cardNames = cards.stream().map(Card::getDisplayName).collect(Collectors.joining(" "));
        room.setGameLog(room.getGameLog() + player.getName() + " 出了 " + getTypeName(type) + "：" + cardNames + "\n");
    }

    /** 开始新一轮：清空桌面，当前玩家成为领导 */
    private void startNewRound() {
        room.getLastPlayedCards().clear();
        room.setLastPlayedType(null);
        room.setPassCount(0);
        // 关键：把 lastPlayedBy 设为 -1，表示新一轮，当前玩家可以出任意牌
        room.setLastPlayedBy(-1);
    }

    /** 设置赢家 */
    private void setWinner(Player player) {
        room.setWinner(player.getName());
        room.setPhase(Phase.FINISHED);
        boolean landlordWin = player.isLandlord();
        room.setGameLog(room.getGameLog() + "\n" + player.getName() + " 获胜！"
            + (landlordWin ? "地主赢了！" : "农民赢了！") + "\n");
    }

    /** 切换到下一个玩家 */
    private void nextPlayer() {
        room.setCurrentPlayerIndex((room.getCurrentPlayerIndex() + 1) % 3);
    }

    /** 从手牌中查找指定id的牌 */
    private List<Card> findCardsInHand(Player player, List<Integer> cardIds) {
        List<Card> result = new ArrayList<>();
        for (Card c : player.getHand()) {
            if (cardIds.contains(c.getId())) {
                result.add(c);
            }
        }
        return result;
    }

    // ======================== 电脑AI ========================

    /** 电脑主动出牌（自己是领导） */
    private List<Card> computerChooseLead(Player player) {
        List<Card> hand = player.getHand();

        // 如果整手牌就是一种牌型，直接出完
        String wholeType = getHandType(hand);
        if (wholeType != null) return hand;

        Map<Integer, List<Card>> rankGroups = groupByRank(hand);

        // 优先出单张
        for (int r = 0; r <= 14; r++) {
            List<Card> group = rankGroups.get(r);
            if (group != null && group.size() == 1 && r < 13) {
                return group;
            }
        }

        // 出对子
        for (int r = 0; r <= 12; r++) {
            List<Card> group = rankGroups.get(r);
            if (group != null && group.size() == 2) {
                return group;
            }
        }

        // 出三条（尽量带一张）
        for (int r = 0; r <= 12; r++) {
            List<Card> group = rankGroups.get(r);
            if (group != null && group.size() == 3) {
                for (int r2 = 0; r2 <= 14; r2++) {
                    if (r2 != r && rankGroups.containsKey(r2)) {
                        List<Card> result = new ArrayList<>(group);
                        result.add(rankGroups.get(r2).get(0));
                        return result;
                    }
                }
                return group;
            }
        }

        // 出最小的
        return Collections.singletonList(hand.get(0));
    }

    /** 电脑跟牌 */
    private List<Card> computerChooseFollow(Player player) {
        List<Card> hand = player.getHand();
        List<Card> lastCards = room.getLastPlayedCards();
        String lastType = room.getLastPlayedType();

        // lastType 为空说明是新一轮，按主动出牌处理
        if (lastType == null || lastCards == null || lastCards.isEmpty()) {
            return computerChooseLead(player);
        }

        // 尝试用炸弹炸（20%概率）
        if (!"BOMB".equals(lastType) && !"ROCKET".equals(lastType)) {
            List<Card> bomb = findBomb(hand);
            if (bomb != null && new Random().nextInt(10) < 2) {
                return bomb;
            }
        }

        Map<Integer, List<Card>> rankGroups = groupByRank(hand);

        switch (lastType) {
            case "SINGLE": {
                int lastRank = lastCards.get(0).getRank();
                for (int r = lastRank + 1; r <= 14; r++) {
                    List<Card> group = rankGroups.get(r);
                    if (group != null && group.size() == 1) {
                        return group;
                    }
                }
                for (int r = lastRank + 1; r <= 12; r++) {
                    List<Card> group = rankGroups.get(r);
                    if (group != null && group.size() >= 2) {
                        return Collections.singletonList(group.get(0));
                    }
                }
                break;
            }
            case "PAIR": {
                int lastRank = lastCards.get(0).getRank();
                for (int r = lastRank + 1; r <= 12; r++) {
                    List<Card> group = rankGroups.get(r);
                    if (group != null && group.size() >= 2) {
                        return Arrays.asList(group.get(0), group.get(1));
                    }
                }
                break;
            }
            case "TRIPLE":
            case "TRIPLE_ONE": {
                int tripleRank = findTripleRank(lastCards);
                for (int r = tripleRank + 1; r <= 12; r++) {
                    List<Card> group = rankGroups.get(r);
                    if (group != null && group.size() >= 3) {
                        if ("TRIPLE_ONE".equals(lastType)) {
                            List<Card> result = new ArrayList<>(group.subList(0, 3));
                            for (int r2 = 0; r2 <= 14; r2++) {
                                if (r2 != r && rankGroups.containsKey(r2)) {
                                    result.add(rankGroups.get(r2).get(0));
                                    return result;
                                }
                            }
                        } else {
                            return Arrays.asList(group.get(0), group.get(1), group.get(2));
                        }
                    }
                }
                break;
            }
            case "STRAIGHT": {
                int len = lastCards.size();
                int lastStart = lastCards.get(0).getRank();
                for (int startRank = lastStart + 1; startRank + len - 1 <= 11; startRank++) {
                    List<Card> straight = findStraight(hand, startRank, len);
                    if (straight != null) return straight;
                }
                break;
            }
            case "BOMB": {
                int lastRank = lastCards.get(0).getRank();
                for (int r = lastRank + 1; r <= 12; r++) {
                    List<Card> group = rankGroups.get(r);
                    if (group != null && group.size() == 4) {
                        return group;
                    }
                }
                break;
            }
            default:
                break;
        }

        return null;
    }

    // ======================== 牌型判断 ========================

    public String getHandType(List<Card> cards) {
        if (cards == null || cards.isEmpty()) return null;

        int size = cards.size();
        List<Integer> ranks = cards.stream().map(Card::getRank).sorted().collect(Collectors.toList());
        Map<Integer, Long> rankCount = ranks.stream()
            .collect(Collectors.groupingBy(r -> r, Collectors.counting()));

        // 火箭：大小王
        if (size == 2 && ranks.contains(13) && ranks.contains(14)) return "ROCKET";

        // 炸弹：四张相同
        if (size == 4 && rankCount.size() == 1) return "BOMB";

        // 单张
        if (size == 1) return "SINGLE";

        // 对子
        if (size == 2 && rankCount.size() == 1) return "PAIR";

        // 三条
        if (size == 3 && rankCount.size() == 1) return "TRIPLE";

        // 三带一
        if (size == 4 && rankCount.size() == 2) {
            if (rankCount.values().stream().anyMatch(c -> c == 3)) return "TRIPLE_ONE";
        }

        // 顺子：5张及以上连续单牌（不含2和王）
        if (size >= 5) {
            boolean allSingle = rankCount.values().stream().allMatch(c -> c == 1);
            boolean noTwoOrJoker = ranks.stream().allMatch(r -> r <= 11);
            if (allSingle && noTwoOrJoker) {
                boolean consecutive = true;
                for (int i = 1; i < ranks.size(); i++) {
                    if (ranks.get(i) - ranks.get(i - 1) != 1) {
                        consecutive = false;
                        break;
                    }
                }
                if (consecutive) return "STRAIGHT";
            }
        }

        return null;
    }

    private boolean canBeat(List<Card> cardsToPlay, String playType,
                            List<Card> lastCards, String lastType) {
        if ("ROCKET".equals(playType)) return true;
        if ("ROCKET".equals(lastType)) return false;

        if ("BOMB".equals(playType) && !"BOMB".equals(lastType)) return true;
        if (!"BOMB".equals(playType) && "BOMB".equals(lastType)) return false;

        if (playType.equals(lastType)) {
            if ("STRAIGHT".equals(playType)) {
                return cardsToPlay.get(0).getRank() > lastCards.get(0).getRank()
                    && cardsToPlay.size() == lastCards.size();
            }
            int myMax = cardsToPlay.stream().mapToInt(Card::getRank).max().orElse(0);
            int lastMax = lastCards.stream().mapToInt(Card::getRank).max().orElse(0);
            return myMax > lastMax;
        }

        return false;
    }

    // ======================== 工具方法 ========================

    private List<Card> findBomb(List<Card> hand) {
        Map<Integer, List<Card>> groups = groupByRank(hand);
        for (int r = 0; r <= 12; r++) {
            List<Card> group = groups.get(r);
            if (group != null && group.size() == 4) return group;
        }
        return null;
    }

    private Map<Integer, List<Card>> groupByRank(List<Card> cards) {
        Map<Integer, List<Card>> map = new TreeMap<>();
        for (Card c : cards) {
            map.computeIfAbsent(c.getRank(), k -> new ArrayList<>()).add(c);
        }
        return map;
    }

    private List<Card> findStraight(List<Card> hand, int startRank, int length) {
        List<Card> result = new ArrayList<>();
        Map<Integer, List<Card>> groups = groupByRank(hand);
        for (int r = startRank; r < startRank + length; r++) {
            if (!groups.containsKey(r)) return null;
            result.add(groups.get(r).get(0));
        }
        return result;
    }

    private int findTripleRank(List<Card> cards) {
        Map<Integer, Long> counts = cards.stream()
            .collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));
        for (Map.Entry<Integer, Long> entry : counts.entrySet()) {
            if (entry.getValue() >= 3) return entry.getKey();
        }
        return -1;
    }

    private String getTypeName(String type) {
        switch (type) {
            case "SINGLE": return "单张";
            case "PAIR": return "对子";
            case "TRIPLE": return "三条";
            case "TRIPLE_ONE": return "三带一";
            case "STRAIGHT": return "顺子";
            case "BOMB": return "炸弹";
            case "ROCKET": return "火箭";
            default: return type;
        }
    }

    public GameRoom getRoom() {
        return room;
    }
}
