# 名刺管理アプリ

本リポジトリは Golang による Clean Architecture を採用する。

## 要求・要件
- 名刺を管理したい。
- もらった名刺を一括管理
  - 登録
  - 会社名や氏名で検索・ソート
  - 登録した名刺の内容を確認

## 仕様
- ユーザー管理
  - ユーザーごとに名刺管理
  - 認証は、email/passwordでJWT利用
- 名刺登録
- 一覧表示
- 詳細表示


## 画像についての詳細
- S3に保存
- 常にバックエンドから接続


## API定義

```yml
openapi: 3.0.3
info:
  title: Business Card Management API
  description: 名刺管理アプリAPI
  version: 1.0.0

servers:
  - url: https://example.com/api

tags:
  - name: business-cards
    description: 名刺管理

paths:
  /auth/register:
    post:
      tags:
        - name: auth
          description: 認証
      summary: ユーザー登録
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/RegisterRequest'
      responses:
        '201':
          description: 作成成功

  /auth/login:
    post:
      tags:
        - name: auth
          description: 認証
      summary: ログイン
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/LoginRequest'
      responses:
        '200':
          description: ログイン成功

  /business-cards:
    get:
      tags:
        - business-cards
      summary: 名刺一覧取得
      description: 会社名または名前検索・各カラムでソート・ページング可能
      parameters:
        - in: query
          name: keyword
          schema:
            type: string
        - in: query
          name: sortBy
          schema:
            type: string
            enum:
              - companyName
              - personName
              - phoneNumber
              - email
        - in: query
          name: sortOrder
          schema:
            type: string
            enum: [asc, desc]
            default: asc
        - in: query
          name: page
          description: ページ番号（1開始）
          schema:
            type: integer
            minimum: 1
            default: 1
        - in: query
          name: size
          description: 1ページ件数
          schema:
            type: integer
            minimum: 1
            maximum: 100
            default: 20
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                type: object
                properties:
                  page:
                    type: integer
                  totalPages:
                    type: integer
                  size:
                    type: integer
                  total:
                    type: integer
                  items:
                    type: array
                    items:
                      $ref: '#/components/schemas/BusinessCardSummary'

    post:
      tags:
        - business-cards
      summary: 名刺登録
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              required:
                - companyName
                - personName
              properties:
                companyName:
                  type: string
                personName:
                  type: string
                phoneNumber:
                  type: string
                email:
                  type: string
                file:
                  type: string
                  format: binary
      responses:
        '201':
          description: 作成成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/BusinessCardDetail'

  /business-cards/{id}:
    get:
      tags:
        - business-cards
      summary: 名刺詳細取得
      parameters:
        - in: path
          name: id
          required: true
          schema:
            type: integer
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/BusinessCardDetail'

    put:
      tags:
        - business-cards
      summary: 名刺更新
      parameters:
        - in: path
          name: id
          required: true
          schema:
            type: integer
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              properties:
                companyName:
                  type: string
                personName:
                  type: string
                phoneNumber:
                  type: string
                email:
                  type: string
                file:
                  type: string
                  format: binary
      responses:
        '200':
          description: 更新成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/BusinessCardDetail'

    delete:
      tags:
        - business-cards
      summary: 名刺削除
      parameters:
        - in: path
          name: id
          required: true
          schema:
            type: integer
      responses:
        '204':
          description: 削除成功

components:
  schemas:
    RegisterRequest:
      type: object
      required:
        - email
        - password
      properties:
        email:
          type: string
          minLength: 3
          maxLength: 100
        password:
          type: string
          minLength: 8
          maxLength: 100

    LoginRequest:
      type: object
      required:
        - email
        - password
      properties:
        email:
          type: string
        password:
          type: string

    BusinessCardSummary:
      type: object
      properties:
        id:
          type: integer
        companyName:
          type: string
        personName:
          type: string
        phoneNumber:
          type: string
        email:
          type: string

    BusinessCardDetail:
      type: object
      properties:
        id:
          type: integer
        companyName:
          type: string
        personName:
          type: string
        phoneNumber:
          type: string
        email:
          type: string
        fileUrl:
          type: string
```


## アーキテクチャ

Clean Architecture を採用する。
依存方向は外側から内側のみ許可する。

```
Controller
    ↓
Usecase
    ↓
Repository(interface)
    ↓
Repository(implementation)
    ↓
Database

Domain
```


## DB

PostgreSQL + docker

- DDL
```plantuml
@startuml
hide circle
skinparam linetype ortho

entity "users" as users {
  * id : bigint <<PK>>
  ---
  email : varchar(255) <<UNIQUE>>
  password_hash : varchar(255)

  created_at : timestamp
  updated_at : timestamp
  deleted_at : timestamp
}

entity "business_cards" as business_cards {
  * id : bigint <<PK>>
  --
  user_id : bigint <<FK>>
  company_name : varchar(255)
  person_name : varchar(255)

  phone_number : varchar(50)
  email : varchar(255)
  file_path : varchar(500)

  created_at : timestamp
  updated_at : timestamp
  deleted_at : timestamp

  --
  <<INDEX>> idx_bc_user_company
  (user_id, company_name)

  <<INDEX>> idx_bc_user_person
  (user_id, person_name)
}

entity "sessions" as sessions {
  * id : VARCHAR(255) <<PK>>
  --
  user_id : bigint <<FK>>
  expired_at : timestamp
  created_at : timestamp
}

users ||--o{ business_cards : owns
users ||--o{ sessions

@enduml
```


## 技術スタック
### バックエンド
- java 21.0.9
- Kotlin
- Spring Boot(Gradle)
- ライブラリ
  - Spring Web
  - Validation
  - Spring Data JPA
  - PostgreSQL Driver
  - Spring Security
  - Spring Boot DevTools
  - Testcontainers
  - Flyway Migration


## 環境変数
少なくとも下記は環境変数かすること
- データベース接続情報（Host, Port, User, Password, DB名）
- S3/オブジェクトストレージの接続情報（Endpoint, Bucket名, AccessKey, SecretKey）
- セッション管理用のクッキー署名用秘密鍵（Cookie Secret / Session Secret）
