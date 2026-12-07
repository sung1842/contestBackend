# 기능 및 구현 명세서
## springboot 프로젝트
1. spingboot, mysql, jwt 로그인 인증 라이브러리 사용
## gemini api를 이용한 서비스 구축
1. ai 서버에서 받아온 데이터를 토대로 연예인 최근 1년 패션 트렌드 분석. (선호하는 색상, 스타일, 아이템)
2. 세부적인 옷 데이터를 분석해서 네이버 쇼핑으로 연결

---

## 🚀 처음 다운받아서 실행하기

이 저장소에는 **API 키, 비밀번호, JWT 서명 키가 들어있지 않습니다.** 받은 뒤 아래 순서대로 본인 값을 발급·입력해야 실행됩니다.

### 0. 준비물
- JDK 21 (`java -version` 으로 확인)
- MySQL 8 (로컬 설치 또는 Docker)
- Python AI 서버(Flask) — 얼굴 동물상 분석용. 별도 프로젝트이며, 로컬 실행 후 ngrok 등으로 공개 주소를 만들면 `FLASK_API_URL` 에 넣습니다.

### 1. 받기

```bash
git clone https://github.com/sung1842/contestBackend.git
cd contestBackend
```

### 2. DB 만들기

```sql
CREATE DATABASE jpadb DEFAULT CHARACTER SET utf8mb4;
```

테이블은 JPA(`ddl-auto=update`)가 서버 시작 시 자동으로 만듭니다.

### 3. 필요한 키 발급받기

| 필요한 것 | 어디서 | `.env` 변수 |
|---|---|---|
| JWT 서명 키 | 터미널에서 `openssl rand -base64 64` (줄바꿈 없이 한 줄로) | `JWT_SECRET` |
| Gemini API 키 | [Google AI Studio](https://aistudio.google.com/apikey) 에서 발급 | `GEMINI_API_KEY` |
| Google Vision 서비스 계정 키(JSON) | [GCP 콘솔](https://console.cloud.google.com/) → IAM → 서비스 계정 → 키 만들기(JSON). Cloud Vision API 사용 설정 및 Product Set 생성 필요 | `.credentials/google-vision-key.json` 로 저장 + `GOOGLE_VISION_PROJECT_ID`, `GOOGLE_VISION_PRODUCT_SET_ID` |
| AI 서버 공개 주소 | Flask 서버 실행 후 `ngrok http 5000` 으로 받은 주소 + `/analyze` | `FLASK_API_URL` |
| DB 계정 | 위에서 만든 MySQL 계정 | `DB_USERNAME`, `DB_PASSWORD` |

### 4. .env 작성 후 실행

```bash
cp .env.example .env     # 복사 후 .env 를 열어 위 값들을 채움
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

- 서버 주소: `http://localhost:9998/twinstar`
- `.env` 는 반드시 **프로젝트 루트(실행하는 위치)** 에 있어야 합니다.
- 시작할 때 `Could not resolve placeholder 'XXX'` 오류가 나면 `.env` 에 `XXX` 변수를 추가하면 됩니다.

---

## 환경변수(.env) 상세

비밀번호, API 키, JWT 서명 키 같은 민감한 값은 코드나 git 에 넣지 않고 **프로젝트 루트의 `.env` 파일**에서 읽어옵니다.
`src/main/resources/application.properties` 는 `${변수명}` 으로 `.env` 값을 참조만 하며, 비밀값은 들어있지 않습니다.

### .env 만들기

```bash
cp .env.example .env
```

그런 다음 `.env` 를 열어 아래 표대로 값을 채웁니다. (`.env` 는 `.gitignore` 에 등록되어 있어 커밋되지 않습니다.)

### 환경변수 목록

| 변수 | 필수 | 설명 | 예시 / 기본값 |
|---|---|---|---|
| `DB_URL` | ✅ | MySQL JDBC 주소 | `jdbc:mysql://127.0.0.1:3306/jpadb` |
| `DB_USERNAME` | ✅ | DB 계정 | `root` |
| `DB_PASSWORD` | ✅ | DB 비밀번호 | (본인 비밀번호) |
| `JWT_SECRET` | ✅ | JWT 서명 키. **Base64 문자열이며 디코딩 후 64바이트 이상** | `openssl rand -base64 64` 로 생성 |
| `JWT_EXPIRATION_MS` | | 토큰 유효시간(ms) | 기본 `3600000` (1시간) |
| `GEMINI_API_KEY` | ✅ | Google Gemini API 키 ([Google AI Studio](https://aistudio.google.com/)에서 발급) | |
| `GOOGLE_VISION_CREDENTIALS_PATH` | | Vision 서비스 계정 키(JSON) 경로 | 기본 `.credentials/google-vision-key.json` |
| `GOOGLE_VISION_PROJECT_ID` | ✅ | GCP 프로젝트 ID | |
| `GOOGLE_VISION_LOCATION` | | Product Set 리전 | 기본 `asia-east1` |
| `GOOGLE_VISION_PRODUCT_SET_ID` | ✅ | Product Set ID | |
| `FLASK_API_URL` | ✅ | AI(Flask) 서버의 얼굴 분석 엔드포인트 전체 주소 (ngrok 사용 시 ngrok 주소 + `/analyze`) | `https://xxxx.ngrok-free.app/analyze` |
| `AI_SERVER_BASE_URL` | | WebClient 가 쓰는 AI 서버 기본 주소 | 기본 `http://localhost:5000` |
| `CORS_ALLOWED_ORIGINS` | | 허용할 프론트엔드 주소 (쉼표로 여러 개) | 기본 `http://localhost:3000` |

### JWT_SECRET 만들기

```bash
openssl rand -base64 64
```

출력된 한 줄(줄바꿈 없이)을 `.env` 의 `JWT_SECRET=` 뒤에 붙여 넣으세요. 키를 바꾸면 이미 발급된 토큰은 모두 무효가 됩니다.

### Google Vision 서비스 계정 키

GCP 콘솔에서 서비스 계정 키(JSON)를 받아 `.credentials/google-vision-key.json` 으로 저장하세요. `.credentials/` 폴더는 `.gitignore` 로 제외됩니다.

### 주의
- `.env`, `.credentials/`, `uploads/` 는 절대 커밋하지 마세요. 업로드된 이미지는 개인정보일 수 있습니다.
- 키를 바꾸면 이전에 발급된 JWT 토큰은 모두 무효가 됩니다.
