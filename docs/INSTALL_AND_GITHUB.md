# 安裝、執行與 GitHub 連動教學

## 一、需要安裝的環境

### 1. Java JDK

目前這台電腦尚未安裝 Java，所以 `javac` 不能編譯。另一台電腦也要先安裝 JDK。

Mac 最簡單方式：

```bash
brew install --cask temurin@21
java -version
javac -version
```

如果電腦沒有 Homebrew，先裝 Homebrew：

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

也可以到 Eclipse Adoptium 官網下載 Temurin JDK 21，Mac M1/M2/M3 選 macOS aarch64，Intel Mac 選 macOS x64。

### 2. MySQL

Mac 用 Homebrew 安裝：

```bash
brew install mysql
brew services start mysql
mysql --version
```

第一次如果 root 沒有密碼，可以直接進入：

```bash
mysql -u root
```

如果你有設定密碼：

```bash
mysql -u root -p
```

### 3. MySQL Connector/J

Java 連 MySQL 需要 JDBC jar。可從 Maven Central 下載最新版，例如目前查到的 `9.7.0`：

```bash
curl -L -o mysql-connector-j-9.7.0.jar \
https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar
```

如果版本更新，只要把網址裡的 `9.7.0` 改成 Maven Central 上的新版本即可。

## 二、建立資料庫

進入專案資料夾：

```bash
cd /Users/ombers/Desktop/1/projects/restaurant-reservation-system
```

執行 SQL：

```bash
mysql -u root -p < sql/create_tables.sql
mysql -u root -p < sql/insert_test_data.sql
```

沒有 root 密碼時可改成：

```bash
mysql -u root < sql/create_tables.sql
mysql -u root < sql/insert_test_data.sql
```

## 三、編譯與執行

```bash
javac -encoding UTF-8 -cp mysql-connector-j-9.7.0.jar $(find src -name "*.java")
java -cp "src:mysql-connector-j-9.7.0.jar" Main
```

Windows PowerShell 可改用：

```powershell
javac -encoding UTF-8 -cp mysql-connector-j-9.7.0.jar (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "src;mysql-connector-j-9.7.0.jar" Main
```

啟動後輸入：

```text
URL: jdbc:mysql://localhost:3306/restaurant_reservation?serverTimezone=Asia/Taipei&characterEncoding=utf8
User: root
Password: 你的 MySQL 密碼，沒有就留空
```

## 四、GitHub 連動

### 1. 建立本地 Git

```bash
cd /Users/ombers/Desktop/1/projects/restaurant-reservation-system
git init
git add .
git commit -m "Complete restaurant reservation database project"
```

### 2. 到 GitHub 建 repo

在 GitHub 新增 repository，例如：

```text
restaurant-reservation-system
```

不要勾選自動產生 README，因為專案內已經有 README。

### 3. 連到 GitHub

把 `你的帳號` 換成自己的 GitHub 帳號：

```bash
git branch -M main
git remote add origin https://github.com/你的帳號/restaurant-reservation-system.git
git push -u origin main
```

之後每次更新：

```bash
git add .
git commit -m "Update project"
git push
```

### 4. 另一台電腦下載

```bash
git clone https://github.com/你的帳號/restaurant-reservation-system.git
cd restaurant-reservation-system
```

然後照本文件的一、二、三步驟安裝環境、建立資料庫、編譯執行。
