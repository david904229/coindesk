package com.yao.coindesk.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CoinVo {

    private String code;
    private String symbol;
    private String rate;
    private String description;

    @JsonProperty("rate_float")
    private BigDecimal rateFloat;

    private String currencyCn;

    @JsonFormat(pattern="yyyy/MM/dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern="yyyy/MM/dd HH:mm:ss")
    private LocalDateTime updateTime;
}
