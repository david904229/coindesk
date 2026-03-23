package com.yao.coindesk.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class CoindeskVo {

    @Data
    public static class TimeVO {
        private String updated;
        private String updatedISO;
        private String updateduk;
    }

    private TimeVO time;
    private String disclaimer;
    private String chartName;
    private Map<String, CoinVo> bpi;
}
