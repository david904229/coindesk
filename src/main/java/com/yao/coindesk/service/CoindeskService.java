package com.yao.coindesk.service;

import com.yao.coindesk.entity.CurrencyEntity;
import com.yao.coindesk.mapper.CurrencyMapper;
import com.yao.coindesk.repository.CurrencyRepository;
import com.yao.coindesk.request.CurrencyRequest;
import com.yao.coindesk.vo.CoinVo;
import com.yao.coindesk.vo.CoindeskVo;
import com.yao.coindesk.vo.CurrencyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CoindeskService {

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private CurrencyMapper currencyMapper;

    public CoindeskVo getCoindesk() {
        String url = "https://kengp3.github.io/blog/coindesk.json";
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, CoindeskVo.class);
    }

    public CoindeskVo convertCoindesk() {
        String url = "https://kengp3.github.io/blog/coindesk.json";
        RestTemplate restTemplate = new RestTemplate();
        CoindeskVo vo = restTemplate.getForObject(url, CoindeskVo.class);
        Map<String, CoinVo> currencies = new LinkedHashMap<>();
        vo.getBpi().forEach((key, bpiCoin) -> {
            CoinVo coinVo = new CoinVo();
            coinVo.setCode(bpiCoin.getCode());
            coinVo.setSymbol(bpiCoin.getSymbol());
            coinVo.setRate(bpiCoin.getRate());
            coinVo.setDescription(bpiCoin.getDescription());
            coinVo.setRateFloat(bpiCoin.getRateFloat());

            currencyRepository.findAll()
                    .stream()
                    .filter(entity -> entity.getCode().equals(key)).findFirst()
                    .ifPresent(entity -> {
                        coinVo.setCurrencyCn(entity.getCurrencyCn());
                        coinVo.setCreateTime(entity.getCreateTime());
                        coinVo.setUpdateTime(entity.getUpdateTime());
                    });
            currencies.put(key, coinVo);
        });
        vo.setBpi(currencies);
        return vo;
    }

    public List<CurrencyVo> getAllCurrency() {
        return currencyMapper.toVOList(currencyRepository.findAll());
    }

    public CurrencyVo getByCode(String code) {
        if (!currencyRepository.existsById(code)) {
            throw new RuntimeException("找不到幣種：" + code);
        }
        return currencyMapper.toVO(currencyRepository.findByCode(code));
    }

    @Transactional
    public CurrencyVo create(CurrencyRequest request) {
        if (currencyRepository.existsById(request.getCode())) {
            throw new RuntimeException("幣種已存在：" + request.getCode());
        }
        CurrencyEntity entity = currencyMapper.toEntity(request);
        return currencyMapper.toVoWithoutUpdateTime(currencyRepository.save(entity));
    }

    @Transactional
    public CurrencyVo update(String code, CurrencyRequest request) {
        if (!currencyRepository.existsById(code)) {
            throw new RuntimeException("找不到幣種：" + code);
        }
        CurrencyEntity entity = currencyRepository.findByCode(code);
        entity.setCurrencyCn(request.getCurrencyCn());
        return currencyMapper.toVO(currencyRepository.save(entity));
    }

    @Transactional
    public void delete(String code) {
        if (!currencyRepository.existsById(code)) {
            throw new RuntimeException("找不到幣種：" + code);
        }
        currencyRepository.deleteById(code);
    }
}
