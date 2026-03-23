package com.yao.coindesk.service;

import com.yao.coindesk.entity.CurrencyEntity;
import com.yao.coindesk.mapper.CurrencyMapper;
import com.yao.coindesk.repository.CurrencyRepository;
import com.yao.coindesk.request.CurrencyRequest;
import com.yao.coindesk.vo.CoinVo;
import com.yao.coindesk.vo.CoindeskVo;
import com.yao.coindesk.vo.CurrencyVo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CoindeskServiceTest {
    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private CurrencyMapper currencyMapper;

    @InjectMocks
    private CoindeskService coindeskService;

    private CurrencyEntity buildEntity(String code, String currencyCn) {
        CurrencyEntity entity = new CurrencyEntity();
        entity.setCode(code);
        entity.setCurrencyCn(currencyCn);
        entity.setCreateTime(LocalDateTime.of(2026, 3, 22, 14, 34));
        entity.setUpdateTime(LocalDateTime.of(2024, 3, 23, 20, 33));
        return entity;
    }

    private CurrencyVo buildVo(String code, String currencyCn) {
        CurrencyVo vo = new CurrencyVo();
        vo.setCode(code);
        vo.setCurrencyCn(currencyCn);
        return vo;
    }

    private CurrencyRequest buildRequest(String code, String currencyCn) {
        CurrencyRequest req = new CurrencyRequest();
        req.setCode(code);
        req.setCurrencyCn(currencyCn);
        return req;
    }

    private CoindeskVo buildCoindeskVo() {
        CoindeskVo vo = new CoindeskVo();
        Map<String, CoinVo> bpi = new LinkedHashMap<>();

        CoinVo usd = new CoinVo();
        usd.setCode("USD");
        usd.setSymbol("&#36;");
        usd.setRate("57,756.298");
        usd.setDescription("United States Dollar");
        usd.setRateFloat(BigDecimal.valueOf(57756.2984));

        bpi.put("USD", usd);
        vo.setBpi(bpi);
        return vo;
    }

    // ==================== getCoindesk ====================

    @Nested
    @DisplayName("getCoindesk()")
    class GetCoindesk {

        @Test
        @DisplayName("應成功呼叫外部 API 並回傳 CoindeskVo")
        void shouldReturnCoindeskVoFromExternalApi() {
            CoindeskVo expected = buildCoindeskVo();

            try (MockedConstruction<RestTemplate> mocked =
                         mockConstruction(RestTemplate.class, (mock, ctx) ->
                                 given(mock.getForObject(anyString(), eq(CoindeskVo.class)))
                                         .willReturn(expected))) {
                CoindeskVo result = coindeskService.getCoindesk();
                assertNotNull(result);
                assertTrue(result.getBpi().containsKey("USD"));
            }
        }
    }


    // ==================== convertCoindesk ====================

    @Nested
    @DisplayName("convertCoindesk()")
    class ConvertCoindesk {

        @Test
        @DisplayName("幣種在DB中存在時，應帶入中文名稱與時間")
        void shouldMergeCurrencyCnWhenEntityExists() {
            // given
            CoindeskVo apiResponse = buildCoindeskVo();
            CurrencyEntity entity = buildEntity("USD", "美元");

            try (MockedConstruction<RestTemplate> mocked =
                         mockConstruction(RestTemplate.class, (mock, ctx) ->
                                 given(mock.getForObject(anyString(), eq(CoindeskVo.class)))
                                         .willReturn(apiResponse))) {

                given(currencyRepository.findById("USD")).willReturn(Optional.of(entity));

                CoindeskVo result = coindeskService.convertCoindesk();
                CoinVo coin = result.getBpi().get("USD");

                assertTrue(result.getBpi().containsKey("USD"));
                assertEquals("美元", coin.getCurrencyCn());
                assertEquals(entity.getCreateTime(), coin.getCreateTime());
                assertEquals(entity.getUpdateTime(), coin.getUpdateTime());
            }
        }

        @Test
        @DisplayName("幣種在 DB 中不存在時，中文名稱應為 null")
        void shouldNotSetCurrencyCnWhenEntityNotFound() {
            // given
            CoindeskVo apiResponse = buildCoindeskVo();

            try (MockedConstruction<RestTemplate> mocked =
                         mockConstruction(RestTemplate.class, (mock, ctx) ->
                                 given(mock.getForObject(anyString(), eq(CoindeskVo.class)))
                                         .willReturn(apiResponse))) {

                given(currencyRepository.findById("USD")).willReturn(Optional.empty());

                CoindeskVo result = coindeskService.convertCoindesk();
                CoinVo coin = result.getBpi().get("USD");

                assertNull(coin.getCurrencyCn());
            }
        }
    }
    // ==================== getAllCurrency ====================

    @Nested
    @DisplayName("getAllCurrency()")
    class GetAllCurrency {

        @Test
        @DisplayName("應回傳所有幣種清單")
        void shouldReturnAllCurrencies() {

            List<CurrencyEntity> entities = Arrays.asList(
                    buildEntity("USD", "美元"),
                    buildEntity("EUR", "歐元")
            );
            List<CurrencyVo> expected = Arrays.asList(
                    buildVo("USD", "美元"),
                    buildVo("EUR", "歐元")
            );
            given(currencyRepository.findAll()).willReturn(entities);
            given(currencyMapper.toVOList(entities)).willReturn(expected);

            List<CurrencyVo> result = coindeskService.getAllCurrency();
            assertEquals(2, result.size());
            assertEquals("USD", result.get(0).getCode());
            assertEquals("EUR", result.get(1).getCode());
        }

        @Test
        @DisplayName("DB 無資料時應回傳空清單")
        void shouldReturnEmptyListWhenNoCurrencies() {
            given(currencyRepository.findAll()).willReturn(Collections.emptyList());
            given(currencyMapper.toVOList(Collections.emptyList())).willReturn(Collections.emptyList());

            List<CurrencyVo> result = coindeskService.getAllCurrency();
            assertTrue(result.isEmpty());
        }
    }

    // ==================== getByCode ====================

    @Nested
    @DisplayName("getByCode()")
    class GetByCode {

        @Test
        @DisplayName("幣種存在時應回傳對應的 CurrencyVo")
        void shouldReturnCurrencyVoWhenExists() {

            CurrencyEntity entity = buildEntity("USD", "美元");
            CurrencyVo expected = buildVo("USD", "美元");
            given(currencyRepository.existsById("USD")).willReturn(true);
            given(currencyRepository.findByCode("USD")).willReturn(entity);
            given(currencyMapper.toVO(entity)).willReturn(expected);

            CurrencyVo result = coindeskService.getByCode("USD");

            assertNotNull(result);
            assertEquals("USD", result.getCode());
            assertEquals("美元", result.getCurrencyCn());
        }

        @Test
        @DisplayName("幣種不存在時應拋出 RuntimeException")
        void shouldThrowExceptionWhenNotExists() {

            given(currencyRepository.existsById("XXX")).willReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> coindeskService.getByCode("XXX"));
            assertTrue(ex.getMessage().contains("找不到幣種：XXX"));
        }
    }

    // ==================== create ====================

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("新幣種應成功儲存並回傳 CurrencyVo")
        void shouldCreateAndReturnCurrencyVo() {

            CurrencyRequest request = buildRequest("TWD", "台幣");
            CurrencyEntity entity = buildEntity("TWD", "台幣");
            CurrencyVo expected = buildVo("TWD", "台幣");

            given(currencyRepository.existsById("TWD")).willReturn(false);
            given(currencyMapper.toEntity(request)).willReturn(entity);
            given(currencyRepository.save(entity)).willReturn(entity);
            given(currencyMapper.toVoWithoutUpdateTime(entity)).willReturn(expected);

            CurrencyVo result = coindeskService.create(request);

            assertNotNull(result);
            assertEquals("TWD", result.getCode());
            verify(currencyRepository, times(1)).save(entity);
        }

        @Test
        @DisplayName("幣種已存在時應拋出 RuntimeException")
        void shouldThrowExceptionWhenAlreadyExists() {

            CurrencyRequest request = buildRequest("USD", "美元");
            given(currencyRepository.existsById("USD")).willReturn(true);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> coindeskService.create(request));

            assertTrue(ex.getMessage().contains("幣種已存在：USD"));
            verify(currencyRepository, never()).save(any());
        }
    }

    // ==================== update ====================

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("幣種存在時應更新中文名稱並回傳")
        void shouldUpdateAndReturnCurrencyVo() {

            CurrencyRequest request = buildRequest("USD", "美金");
            CurrencyEntity entity = buildEntity("USD", "美元");
            CurrencyVo expected = buildVo("USD", "美金");

            given(currencyRepository.existsById("USD")).willReturn(true);
            given(currencyRepository.findByCode("USD")).willReturn(entity);
            given(currencyRepository.save(entity)).willReturn(entity);
            given(currencyMapper.toVO(entity)).willReturn(expected);

            CurrencyVo result = coindeskService.update("USD", request);
            assertEquals("美金", result.getCurrencyCn());
            verify(currencyRepository, times(1)).save(entity);
        }

        @Test
        @DisplayName("幣種不存在時應拋出 RuntimeException")
        void shouldThrowExceptionWhenNotExists() {

            CurrencyRequest request = buildRequest("XXX", "測試");
            given(currencyRepository.existsById("XXX")).willReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> coindeskService.update("XXX", request));

            assertTrue(ex.getMessage().contains("找不到幣種：XXX"));
            verify(currencyRepository, never()).save(any());
        }

        @Test
        @DisplayName("更新時應將新的中文名稱設定到 entity")
        void shouldSetNewCurrencyCnOnEntity() {

            CurrencyRequest request = buildRequest("USD", "美金");
            CurrencyEntity entity = buildEntity("USD", "美元");

            given(currencyRepository.existsById("USD")).willReturn(true);
            given(currencyRepository.findByCode("USD")).willReturn(entity);
            given(currencyRepository.save(any())).willReturn(entity);
            given(currencyMapper.toVO(any())).willReturn(buildVo("USD", "美金"));

            coindeskService.update("USD", request);
            assertEquals("美金", entity.getCurrencyCn());
        }
    }

    // ==================== delete ====================

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("幣種存在時應成功刪除")
        void shouldDeleteWhenExists() {

            given(currencyRepository.existsById("USD")).willReturn(true);

            coindeskService.delete("USD");

            verify(currencyRepository, times(1)).deleteById("USD");
        }

        @Test
        @DisplayName("幣種不存在時應拋出 RuntimeException 且不執行刪除")
        void shouldThrowExceptionWhenNotExists() {

            given(currencyRepository.existsById("XXX")).willReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> coindeskService.delete("XXX"));

            assertTrue(ex.getMessage().contains("找不到幣種：XXX"));
            verify(currencyRepository, never()).deleteById(any());
        }
    }
}
