# 餐廳訂位管理系統

這是一個資料庫系統期末專題範例，主題為「餐廳店員使用的訂位管理系統」。系統使用 Java Swing 製作圖形化介面，並透過 JDBC 連接 MySQL 資料庫。

## 專案內容

- `sql/create_tables.sql`: 建立資料庫與五張主要資料表。
- `sql/insert_test_data.sql`: 範例桌型、餐桌、顧客、訂位與付款資料。
- `sql/queries.sql`: 作業要求的 7 個常用 SQL 查詢。
- `src/model/`: 五張資料表對應的 Java Model。
- `src/util/DBUtil.java`: Java 連接 MySQL 的 JDBC 工具。
- `src/dao/`: 五張資料表對應的 DAO，包含 SELECT、INSERT、UPDATE、DELETE。
- `src/view/`: Java Swing GUI 畫面。
- `src/Main.java`: 主程式入口。
- `src/RestaurantReservationApp.java`: 早期單檔版本，保留作備用參考。
- `outputs/test_data.xlsx`: 測試資料集 Excel 檔。
- `docs/INSTALL_AND_GITHUB.md`: 安裝、執行與 GitHub 連動教學。
- `docs/資料庫系統期末專題_修正版.docx`: 依原報告修正 SQL 小錯並補上程式碼檔案對應。
- `docs/餐廳訂位管理系統_專題報告.docx`: 依範例格式整理的正式書面報告。
- `docs/project_report.docx`: 與正式書面報告相同內容，英文檔名備用版。
- `docs/report.md`: 可放入報告的專案說明。
- `docs/erd.md`: ERD 與資料表關聯說明。

## 對應公告要求

| 公告要求 | 本專案對應檔案 |
| --- | --- |
| 明確的資料庫應用主題 | 餐廳訂位管理系統 |
| 三人一組至少七個查詢項目功能 | Java 程式選單共 13 個功能，SQL 查詢共 10 個範例 |
| 資料表至少 4 種 | `Customer`、`TableType`、`RestaurantTable`、`Reservation`、`Payment` 共 5 張 |
| 3 人一組有效程式碼至少 250 行 | `src/RestaurantReservationApp.java` 約 542 行 |
| 建立資料表 SQL 檔 | `sql/create_tables.sql` |
| 測試資料集 Excel 檔 | `outputs/test_data.xlsx` |
| 書面報告 | `docs/資料庫系統期末專題_修正版.docx`、`docs/餐廳訂位管理系統_專題報告.docx`、`docs/project_report.docx`、`docs/report.md`、`docs/erd.md` |

## 資料表

1. `Customer` 顧客資料表
2. `TableType` 桌型資料表
3. `RestaurantTable` 餐桌資料表
4. `Reservation` 訂位資料表
5. `Payment` 付款紀錄表

## 執行步驟

1. 在 MySQL 執行：

```bash
mysql -u root -p < sql/create_tables.sql
mysql -u root -p < sql/insert_test_data.sql
```

2. 下載 MySQL Connector/J，並把 jar 檔放在專案根目錄，例如：

```bash
curl -L -o mysql-connector-j-9.7.0.jar \
https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar
```

3. 編譯：

```bash
javac -encoding UTF-8 -cp mysql-connector-j-9.7.0.jar $(find src -name "*.java")
```

4. 執行：

```bash
java -cp "src:mysql-connector-j-9.7.0.jar" Main
```

5. 若資料庫帳號密碼不同，啟動時可輸入設定；預設值為：

```text
URL: jdbc:mysql://localhost:3306/restaurant_reservation?serverTimezone=Asia/Taipei&characterEncoding=utf8
User: root
Password: 空白
```

## 功能

- 查看所有顧客資料
- 依姓名或電話查詢顧客
- 新增與修改顧客資料
- 查看餐桌、桌型、容量與狀態
- 查詢目前空桌
- 新增訂位
- 檢查同一餐桌是否有時段重疊，避免重複訂位
- 查詢今日訂位與指定日期訂位
- 取消訂位
- 建立付款紀錄
- 查詢未付款訂位
