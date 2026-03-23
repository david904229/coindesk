# coindesk

## 環境 & 版本
* Build Tool：Maven
* JDK：8
* Spring-boot：2.7.6
* 資料庫：H2 (ORM: Spring Data JPA)

## 功能
* 呼叫 coindesk API
* 轉換 coindesk API 回傳的資料格式 (加入幣別中文名稱以及時間)
* 查詢/新增/修改/刪除 幣別中文資料表 API

## 資料庫 Schema
| 欄位名稱 | 資料型態        | 描述     | 空值 | KEY |
|:---------|:------------|:-------|----|:----|
| code     | VARCHAR(10) | 幣別代碼  | N  | PK  |
| name     | VARCHAR(50) | 幣別中文名稱 | N  |     |
| create_time | DATETIME    | 建立時間   | Y  |     |
| update_time | DATETIME    | 修改時間   | Y  |     |

Init Table 檔案：src/main/resources/initTable.sql

## API 設計
| HTTP Method | URL                              | 描述                        |
|:------------|:---------------------------------|:--------------------------|
| GET         | /api/v1/coindesk                 | 查詢 coindesk API 資料        |
| GET         | /api/v1/coindesk/convert | 查詢 coindesk API 回傳資料的轉換格式 |
| GET         | /api/v1/coindesk/currency        | 查詢幣別中文對應表                 |
| POST        | /api/v1/coindesk/currency        | 新增幣別對應中文                  |
| PUT         | /api/v1/coindesk/currency/{code} | 修改幣別對應中文                  |
| DELETE      | /api/v1/coindesk/currency/{code} | 刪除幣別對應中文資料                |

## API 測試

#### 1. 查詢 coindesk API 資料
<img src="src/main/resources/static/images/getCoindesk.jpg" width="60%">

#### 2. 查詢 coindesk API 回傳資料的轉換格式
<img src="src/main/resources/static/images/convertCoindesk.jpg" width="60%">

#### 3. 查詢幣別中文對應表、找不到幣別資料
<img src="src/main/resources/static/images/getCurrency.jpg" width="60%">
<img src="src/main/resources/static/images/getCurrencyNotFound.jpg" width="60%">

#### 4. 新增幣別對應中文、新增已存在的幣種
<img src="src/main/resources/static/images/addCurrency.jpg" width="60%">
<img src="src/main/resources/static/images/addCurrencyDuplicate.jpg" width="60%">

#### 5. 修改幣別對應中文、找不到要修改的幣種
<img src="src/main/resources/static/images/updateCurrency.jpg" width="60%">
<img src="src/main/resources/static/images/updateCurrencyNotFound.jpg" width="60%">

#### 6. 刪除幣別對應中文資料、找不到要刪除的幣種
<img src="src/main/resources/static/images/deleteCurrency.jpg" width="60%">
<img src="src/main/resources/static/images/deleteCurrencyNotFound.jpg" width="60%">

## 單元測試
<img src="src/main/resources/static/images/unitTest.png" width="50%">