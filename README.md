# 献立メーカー

**「今日なに作ろう？」と毎日悩む家庭のために、1週間分の献立と買い物リストをおまかせで作るWebアプリです。**

<p>
  <img src="docs/images/05_plan.png" width="240" alt="1週間の献立の画面">
  <img src="docs/images/09_shopping.png" width="240" alt="買い物リストの画面">
  <img src="docs/images/12_steps.png" width="240" alt="作り方の画面">
</p>

## 概要

ボタンを1回押すと、主菜・副菜・汁物の3品を1週間分まとめて提案します。気に入らない所だけを変えると、買い物リストまで自動でできあがります。
料理が得意でない人が、スマホを見ながら使うことを考えて作りました。

| できること | 内容 |
|---|---|
| おまかせ献立 | 家族の条件（人数・苦手な食材・辛い物・平日の調理時間など）と、使いたい食材に合わせて、今週・来週の献立を作る |
| 差し替え | 1品ずつ「別のにする」「一覧から選ぶ」「なしにする」で変えられる |
| 買い物リスト | 1週間分の材料を売り場ごとにまとめ、量を合計する。買った物に印を付けられる |
| 人数に合わせた分量 | 家族の人数（1〜10人）を決めると、材料・作り方・買い物リストの量がその人数分になる |
| 買い物メモ | 洗剤など、献立のほかに買う物を買い物リストに書き足せる |
| 栄養バランス | 1日の献立のカロリー・PFC（たんぱく質・脂質・炭水化物）・塩分・野菜の量を出し、目標と比べる |
| 料理を探す | 113品を、種類・ジャンル・調理時間・材料などで絞り込む |
| 作り方 | 材料・手順・コツに加え、無い材料の代用品や、「薄切り」などの言葉の説明も見られる |
| うちの料理 | 自分の料理を登録・編集・削除でき、おまかせ献立にも入る |
| ログイン | 献立や登録した料理は、家庭ごとに分かれる。一度ログインすると30日間続く |

## 開発した背景

妻の「料理を作るのは嫌いじゃないけど、何を作るか考えるのが大変」という一言がきっかけです。
私も料理をするようになり、毎日の献立決めと買い物の大変さや、一度しか使わない調味料を買ってしまうもったいなさを感じました。

そこで、献立決めから買い物までをまとめて楽にするアプリを作りました。家でも実際に使うつもりです。

## 工夫したこと

### 検索ボタンをやめて、作り方をアプリの中に入れた

初めは、外部のレシピを検索するボタンを付ける案でした。でも、それでは「ただのウェブ検索」と変わらず、あまり意味がないと思いました。
そこで、作り方・コツ・代用品をアプリの中で見られるようにしました。

### 料理が得意でない人を基準にした

献立に困ってこのアプリを使うのは、料理が得意でない人だと考えました。
そこで、「大さじ」「少々」などの言葉の意味や、材料が無い時の代わりも見られるようにしました。

### 自分で使ってみて直した

スマホで使ってみると、画面の下にあったメニューは、初めて見る人には分かりにくいと感じました。そこで上に移し、名前も「買い物リスト」「料理を探す」と分かりやすくしました。
家族の人数も選べるようにして、材料と買い物リストの量がその人数分になるようにしました。

### 栄養と食べたい物の両立

栄養バランスだけで選ぶと、唐揚げやとんかつがほとんど出なくなりました。
そこで主菜は自由に選び、副菜と汁物でバランスを整えるようにしました。料理が100品の時点で400週分を作って比べると、PFCが3つとも目標に入る日は26%から51%に増えました。

### 苦手な食材の書き方を気にしなくてよい

「人参」と「にんじん」、「きのこ」と「しめじ」のように、書き方や呼び方がちがっても同じ食材だと分かるようにしました。
書いている途中で、どの材料が当てはまり、何品の料理が外れるかを画面に出すので、思いちがいにも気づけます。

### 買い忘れと買いすぎを減らす

- 「1/2個」と「1個」は「1と1/2個」のように、分数のまま足します。
- 「買った」の印は、どの料理の分かまで記録します。買い物の後で献立を変えても、足りない分だけが残ります。
- 1品でしか使わない調味料には「この1品だけ」と出して、買う前に気づけるようにしました。
- 家族の人数に合わせて量を計算し、「112.5g」は「115g」、「3と3/4個」は「4個」のように、量りやすい数に丸めます。

### 個人情報を集めない

登録は、ユーザー名とパスワードだけです。住所や生年月日は献立作りに使わないので、集めないことにしました。
パスワードは元に戻せない形（BCrypt）で保存し、他の家庭の献立や料理は見ることも変えることもできません。

## 苦労したことと、解決の方法

### どの機能を入れて、どれを入れないか

一番悩んだのは、アプリのイメージを固めることでした。どんな機能があれば便利か、要らない物はないか、使いやすいかを考えながら決めました。
たとえば栄養素やPFCバランスは、自分が使うなら欲しいと思ったので追加しました。

### 開発の途中でつまずいたこと

原因の調査と修正は、主にClaudeが行いました。

| つまずいたこと | 原因 | 解決 |
|---|---|---|
| 画面のビルドが、Windowsの保護機能に止められた | ビルドに使う部品（Rollup）の実行ファイルが止められていた | 保護は切らず、止められないWebAssembly版の部品に替えた |
| 料理を選ぶ画面が真っ白になった | 画面を上に戻す`scrollTo`が新しいChromeでは値を返し、Reactの`useEffect`が片付け用の関数と取り違えた | 値を返さない書き方に直した |
| レシピの味が薄くなりそうな料理があった | 「塩で味をととのえる」としか書いていないなど、塩の量が足りなかった | 113品の塩分の濃さを計算で点検し、21品の分量を見直した |

## AIの活用について

このアプリは、AI（Claude）と対話しながら制作しました。
何を作るか、誰のためのアプリか、どう使えると便利かは自分で考え、出てきた案を選んだり直したりしながら進めました。コードとレシピの文章は主にClaudeが書き、動作は自分でも確かめています。

レシピは一般的な作り方をもとに書いたもので、全品の試作はしていません。

## 画面

本番環境には公開していないため、画面を載せます。

| ログイン | 新規登録 | 家族の条件 |
|---|---|---|
| <img src="docs/images/01_login.png" width="240" alt="ログイン画面"> | <img src="docs/images/02_signup.png" width="240" alt="新規登録画面"> | <img src="docs/images/03_settings.png" width="240" alt="家族の条件の画面"> |
| ユーザー名とパスワードでログイン | 登録に必要なのは2項目だけ | 辛い物・調理時間・変わり種の数を決める |

| おまかせ献立 | 1週間の献立 | 栄養バランス |
|---|---|---|
| <img src="docs/images/04_home_empty.png" width="240" alt="おまかせ献立の画面"> | <img src="docs/images/05_plan.png" width="240" alt="1週間の献立の画面"> | <img src="docs/images/06_balance.png" width="240" alt="栄養バランスの画面"> |
| 使いたい食材を入れて、ボタンを押す | 主菜・副菜・汁物が7日分できる | 緑の帯が目標、黒い線が今の割合 |

| 差し替え | 一覧から選ぶ | 買い物リスト |
|---|---|---|
| <img src="docs/images/07_change.png" width="240" alt="差し替えの画面"> | <img src="docs/images/08_choose.png" width="240" alt="料理を選ぶ画面"> | <img src="docs/images/09_shopping.png" width="240" alt="買い物リストの画面"> |
| 気に入らない1品だけを変える | 副菜の欄なら、副菜だけが並ぶ | 売り場ごとに並び、押すと印が付く |

| 料理の一覧 | 料理の詳細 | 作り方と栄養 |
|---|---|---|
| <img src="docs/images/10_dishes.png" width="240" alt="料理の一覧画面"> | <img src="docs/images/11_dish.png" width="240" alt="料理の詳細画面"> | <img src="docs/images/12_steps.png" width="240" alt="作り方の画面"> |
| 種類・ジャンル・時間・材料で絞り込む | 材料を押すと、代用品が見られる | 点線の言葉を押すと、説明が出る |

| 料理の登録・編集 |
|---|
| <img src="docs/images/13_new_dish.png" width="240" alt="料理の登録画面"> |
| 自分の料理を追加する（編集も同じ画面） |

## 使用技術

| 分類 | 技術 |
|---|---|
| フロントエンド | React 19 / React Router 8 / Vite 7 / CSS |
| バックエンド | Java 21 / Spring Boot 4（Web MVC・Data JPA・Security・Validation） |
| データベース | H2 Database（ファイルに保存） |
| 認証 | Spring Security（セッション方式・CSRF対策・BCrypt）/ Spring Session（ログインの状態をデータベースに保存） |
| テスト・点検 | JUnit 5 / MockMvc / AssertJ / ESLint |
| 開発 | Git / GitHub / Maven / npm / Claude |

## ER図

```mermaid
erDiagram
    users ||--o{ weekly_plans : "作る"
    users |o--o{ dishes : "登録する"
    users ||--o{ shopping_memos : "書く"
    users ||--o{ disliked_ingredients : "苦手な食材"
    weekly_plans ||--|{ plan_items : "7日×3品の欄"
    categories ||--o{ plan_items : "欄の種類"
    categories ||--o{ dishes : "種類"
    dishes |o--o{ plan_items : "入る"
    dishes ||--o{ dish_ingredients : "使う"
    ingredients ||--o{ dish_ingredients : "使われる"
    ingredients ||--o{ substitutes : "代用品"
    dishes ||--o{ dish_genres : ""
    genres ||--o{ dish_genres : ""
    plan_items ||--o{ plan_item_bought : "買った物"
    ingredients ||--o{ plan_item_bought : ""

    users {
        bigint id PK
        varchar username UK "ユーザー名"
        varchar password "BCryptで変換した値"
        boolean no_spicy "辛い料理を入れない"
        int weekday_max_minutes "平日の調理時間の上限（空は上限なし）"
        int adventurous_per_week "変わり種の週の上限"
        int family_size "家族の人数"
    }
    disliked_ingredients {
        bigint user_id PK, FK
        int position PK "書いた順番"
        varchar name "食材の言葉"
    }
    shopping_memos {
        bigint id PK
        bigint user_id FK
        varchar name "買う物"
        boolean bought "買った"
    }
    weekly_plans {
        bigint id PK
        bigint user_id FK
        date start_date "その週の月曜日"
    }
    plan_items {
        bigint id PK
        bigint plan_id FK
        int day_index "0が月曜、6が日曜"
        bigint category_id FK
        bigint dish_id FK "空は「なし」"
    }
    plan_item_bought {
        bigint plan_item_id PK, FK
        bigint ingredient_id PK, FK
    }
    dishes {
        bigint id PK
        bigint user_id FK "空は共通の料理"
        bigint category_id FK
        varchar name "料理名"
        int cook_minutes "調理時間（分）"
        boolean spicy "辛い"
        varchar main_type "肉・魚・その他（主菜だけ）"
        varchar steps "作り方"
        varchar tip "コツ"
        varchar taste "どんな味か（変わり種だけ）"
        varchar memo "メモ"
        varchar recipe_url "参考にしたレシピ"
    }
    dish_ingredients {
        bigint id PK
        bigint dish_id FK
        bigint ingredient_id FK
        varchar amount "分量（4人分）"
    }
    ingredients {
        bigint id PK
        varchar name UK "材料名"
    }
    substitutes {
        bigint id PK
        bigint ingredient_id FK
        varchar name "代わりの材料"
        varchar note "使う時のひとこと"
    }
    categories {
        bigint id PK
        varchar name UK "主菜・副菜・汁物"
    }
    genres {
        bigint id PK
        varchar name UK "和食・丼など"
    }
    dish_genres {
        bigint dish_id PK, FK
        bigint genre_id PK, FK
    }
```

このほかに、ログインの状態を置くSpring Sessionの表（`spring_session`・`spring_session_attributes`）があります。

## ローカルでの起動方法

必要なもの：Git、Java 21、Node.js 24

ターミナルを2つ使います。下はWindows（PowerShell）の書き方です。Mac・Linuxでは、`.\mvnw.cmd`を`sh mvnw`に読みかえてください。

### 1. 取得する

```powershell
git clone https://github.com/kiiroibutabokulove-ui/kondate-app.git
cd kondate-app
```

### 2. バックエンドを起動する

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

データベースの準備や設定は要りません。最初の起動で、113品の料理が自動で登録されます。

データベースにパスワードを付けたい時は、**最初の起動の前に**`.env.example`を`.env`という名前でコピーし、`DB_PASSWORD`を書いてください。

### 3. フロントエンドを起動する（もう1つのターミナルで）

`kondate-app`フォルダで実行します。

```powershell
cd frontend
npm install
npm run dev
```

### 4. 開く

ブラウザで http://localhost:5173 を開き、「新規登録」から始めます。

### スマホで開く（任意）

パソコンと同じWi-Fiにつないだスマホからも使えます。バックエンドを起動したまま、`npm run dev`の代わりに次を実行します。

```powershell
cd frontend
npm run phone
```

`Network:`の行に出た`http://192.168.…:4173/`を、スマホのブラウザで開きます。
同じWi-Fiにいる人なら誰でも開けるので、自宅のWi-Fiだけで使ってください。

### まとめて起動する（任意）

一度`frontend`で`npm install`をしておけば、次からは`start.cmd`をダブルクリックするだけで、バックエンドの起動・画面のビルド・ブラウザで開くところまで進みます（Windows以外では`node start.mjs`）。開いた窓を閉じると、全部止まります。

### テスト

```powershell
cd backend
.\mvnw.cmd test
```

## 作ってみて感じたこと

実際に作ってみると、世の中にあるアプリやシステムが、よく考え込まれたものだと分かりました。それに比べると、自分のアプリはまだ安っぽく感じます。もっと凝ったアプリを作るために何が必要かを、これから考えていきたいです。

AIを使うと、当初は予定していなかった仕組みや考えもすぐに反映できるので、とても便利だと感じました。

## 今後の展望

- 料理のお気に入り
- 夫婦それぞれのアカウントでの共有（今は同じアカウントを使う）
- 冷蔵庫にある食材の、バーコードでの登録

## 出典

- 栄養の計算：「日本食品標準成分表（八訂）増補2023年」（文部科学省）を加工して作成しました。成分表に無い一部の食材は、近い食品の値を使っています。 https://www.mext.go.jp/
- 栄養バランスの目標：「日本人の食事摂取基準（2025年版）」（厚生労働省） https://www.mhlw.go.jp/
- 栄養の値は目安です。治療のための食事には使わず、医師や管理栄養士に相談してください。
- ログイン画面の写真：Alison Pang（Unsplash） https://unsplash.com/photos/6NpRwu6EZwo
