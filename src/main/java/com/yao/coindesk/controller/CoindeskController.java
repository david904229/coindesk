package com.yao.coindesk.controller;

import com.yao.coindesk.request.CurrencyRequest;
import com.yao.coindesk.service.CoindeskService;
import com.yao.coindesk.vo.CoindeskVo;
import com.yao.coindesk.vo.CurrencyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coindesk")
public class CoindeskController {

    @Autowired
    private CoindeskService coindeskService;

    //取得原始的Coindesk資料
    @GetMapping
    public CoindeskVo getCoindesk() {
        return coindeskService.getCoindesk();
    }

    //取得轉換後的Coindesk資料
    @GetMapping("/convert")
    public CoindeskVo convertCoindesk() {
        return coindeskService.convertCoindesk();
    }

    //取得全部幣種資料
    @GetMapping("/currency")
    public List<CurrencyVo> getAll() {
        return coindeskService.getAllCurrency();
    }

    //根據幣種代碼取得幣種資料
    @GetMapping("/currency/{code}")
    public ResponseEntity<?> getByCode(@PathVariable String code) {
        try {
            CurrencyVo vo = coindeskService.getByCode(code);
            return ResponseEntity.ok(vo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    //新增幣種資料
    @PostMapping("/currency")
    public ResponseEntity<?> create(@RequestBody CurrencyRequest request) {
        try {
            CurrencyVo vo = coindeskService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(vo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    //更新幣種資料
    @PutMapping("/currency/{code}")
    public ResponseEntity<?> update(@PathVariable String code, @RequestBody CurrencyRequest request) {
        try {
            CurrencyVo vo = coindeskService.update(code, request);
            return ResponseEntity.status(HttpStatus.OK).body(vo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    //刪除幣種資料
    @DeleteMapping("/currency/{code}")
    public ResponseEntity<?> delete(@PathVariable String code) {
        try {
            coindeskService.delete(code);
            return ResponseEntity.ok("刪除成功：" + code);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

}
