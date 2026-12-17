# 献立メーカー

1週間分の献立（主菜・副菜・汁物）と買い物リストを作るWebアプリです。開発中です。

## ローカルでの起動

必要なもの：Java 21、Node.js 24

1. バックエンド（http://localhost:8080）

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

2. フロントエンド（別のターミナルで）

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

3. ブラウザで http://localhost:5173 を開く

## テスト

```powershell
cd backend
.\mvnw.cmd test
```
