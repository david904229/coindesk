package com.yao.coindesk.mapper;

import com.yao.coindesk.entity.CurrencyEntity;
import com.yao.coindesk.request.CurrencyRequest;
import com.yao.coindesk.vo.CurrencyVo;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CurrencyMapper {

    @Named("withoutUpdateTime")
    @Mapping(target = "updateTime", ignore = true)
    CurrencyVo toVoWithoutUpdateTime(CurrencyEntity entity);  // 新增用

    @Named("withUpdateTime")
    CurrencyVo toVO(CurrencyEntity entity);

    @IterableMapping(qualifiedByName = "withUpdateTime")
    List<CurrencyVo> toVOList(List<CurrencyEntity> entities);

    CurrencyEntity toEntity(CurrencyRequest request);
}
