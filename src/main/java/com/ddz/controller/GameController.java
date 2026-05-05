package com.ddz.controller;

import com.ddz.model.GameRoom;
import com.ddz.service.GameService;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 斗地主游戏控制器 - 提供 REST API 给前端调用
 */
@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * 开始新游戏
     * GET /api/new
     */
    @GetMapping("/new")
    public GameRoom newGame() {
        return gameService.startNewGame();
    }

    /**
     * 叫地主
     * POST /api/bid  body: {"bid": 3}
     */
    @PostMapping("/bid")
    public GameRoom bid(@RequestBody Map<String, Integer> body) {
        int bid = body.getOrDefault("bid", 0);
        return gameService.humanBid(bid);
    }

    /**
     * 出牌
     * POST /api/play  body: {"cards": [0, 13, 26]}
     * cards 为空数组表示不出
     */
    @PostMapping("/play")
    public GameRoom play(@RequestBody Map<String, List<Integer>> body) {
        List<Integer> cards = body.getOrDefault("cards", Collections.emptyList());
        return gameService.humanPlay(cards);
    }

    /**
     * 获取当前游戏状态
     * GET /api/state
     */
    @GetMapping("/state")
    public GameRoom getState() {
        return gameService.getRoom();
    }
}
