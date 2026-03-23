package com.yao.coindesk.entity;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "currency")
public class CurrencyEntity {

    @Id
    @Column(name = "code")
    private String code;

    @Column(name = "currency_cn")
    private String currencyCn;

    @Column(name = "create_time",
            updatable = false,
            columnDefinition = "DATETIME DEFAULT NOW()")
    @DateTimeFormat(pattern="yyyy/MM/dd HH:mm:ss")
    @CreationTimestamp
    private LocalDateTime createTime;

    @Column(name = "update_time",
            insertable = false)
    @DateTimeFormat(pattern="yyyy/MM/dd HH:mm:ss")
    @UpdateTimestamp
    private LocalDateTime updateTime;
}
