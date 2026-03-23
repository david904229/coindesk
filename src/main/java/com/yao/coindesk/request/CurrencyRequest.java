package com.yao.coindesk.request;

import lombok.Data;

@Data
public class CurrencyRequest {
    private String code;
    private String currencyCn;
}
