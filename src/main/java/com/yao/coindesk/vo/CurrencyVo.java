package com.yao.coindesk.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CurrencyVo {

    private String code;
    private String currencyCn;

    @JsonFormat(pattern="yyyy/MM/dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern="yyyy/MM/dd HH:mm:ss")
    private LocalDateTime updateTime;

}
