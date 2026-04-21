package com.example.voting;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VoteController {

    private final VoteMapper mapper;

    // 取得所有投票項目
    @GetMapping("/items")
    public List<VoteItem> getItems() {
        return mapper.getItems();
    }

    // 新增項目（後台）
    @PostMapping("/items")
    public void addItem(@RequestBody ItemReq req) {
        if (req.getItemName() == null || req.getItemName().isBlank() || req.getItemName().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "項目名稱不得為空且不超過 100 字");
        }
        mapper.addItem(req.getItemName().trim());
    }

    // 更新項目（後台）
    @PutMapping("/items/{id}")
    public void updateItem(@PathVariable int id, @RequestBody ItemReq req) {
        if (req.getItemName() == null || req.getItemName().isBlank() || req.getItemName().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "項目名稱不得為空且不超過 100 字");
        }
        mapper.updateItem(id, req.getItemName().trim());
    }

    // 刪除項目（後台）
    @DeleteMapping("/items/{id}")
    public void deleteItem(@PathVariable int id) {
        mapper.deleteItem(id);
    }

    // 投票（可多選，每個 itemId 呼叫一次）
    @PostMapping("/vote")
    public void vote(@RequestBody VoteReq req) {
        if (req.getVoterName() == null || req.getVoterName().isBlank() || req.getVoterName().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "姓名不得為空且不超過 50 字");
        }
        if (req.getItemIds() == null || req.getItemIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "請至少選一個項目");
        }
        for (int itemId : req.getItemIds()) {
            mapper.vote(req.getVoterName().trim(), itemId);
        }
    }

    // ---- Request 物件 ----
    @Data static class ItemReq { private String itemName; }
    @Data static class VoteReq { private String voterName; private List<Integer> itemIds; }
}
