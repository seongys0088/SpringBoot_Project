# 📚 BookMarket

Spring Boot로 만든 **온라인 도서 쇼핑몰** 연습 프로젝트입니다.
도서 목록 조회부터 장바구니, 주문, 회원 관리, 게시판, 리뷰까지 쇼핑몰의 기본 흐름을 구현했습니다.

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| Language | Java 24 |
| Framework | Spring Boot 4.1, Spring MVC, Spring Security, Spring Data JPA |
| View | Thymeleaf (+ thymeleaf-extras-springsecurity6), Bootstrap |
| Database | MySQL (도서: JdbcTemplate / 회원·주문·게시판 등: JPA) |
| 기타 | Lombok, Log4j2, Bean Validation, Gradle |

## 주요 기능

### 도서
- 전체 도서 목록, 카테고리별 조회, 매트릭스 변수를 이용한 필터 조회 (`/books/filter/bookFilter;publisher=..;category=..`)
- 도서 상세 보기, 표지 이미지 업로드·다운로드
- 도서 등록·수정·삭제 (관리자 전용)
- 최근 본 도서 (브라우저 localStorage에 최대 8권 저장)
- 도서 리뷰 작성·삭제 (로그인 필요)

### 장바구니 · 주문
- 장바구니 담기, 수량 변경, 삭제
- 주문 단계: 고객 정보 → 배송 정보 → 주문 확인 → 주문 완료
- 주문 상태 관리: `접수 → 배송 중 → 배송 완료` 또는 `취소` (취소 시 재고 복구)
- 재고 부족 시 주문 차단

### 회원
- 회원 가입, 정보 수정, 탈퇴
- 로그인 / 로그아웃 (BCrypt 비밀번호 암호화)
- 로그인 5회 연속 실패 시 해당 아이디 5분간 잠금
- 마이페이지: 내 주문 내역 조회 및 주문 취소(접수 상태일 때)

### 게시판
- 게시글 목록(페이징), 작성·수정·삭제
- 댓글 작성·삭제

### 관리자
- 전체 주문 목록·상세 조회, 주문 상태 변경, 주문 삭제
- 도서 등록·수정·삭제

### 기타
- 다국어 지원: 한국어 / 영어 / 일본어 (`?lang=ko`, `?lang=en`, `?lang=ja`)
- CSRF 보호, URL별 권한 설정 (USER / ADMIN)
- 공통 예외 처리 및 에러 페이지
- 요청 모니터링·감사(Auditing) 인터셉터, 로깅(Log4j2)

## 실행 방법

### 1. 준비물
- JDK 24
- MySQL 8.x

### 2. 데이터베이스 생성
```sql
CREATE DATABASE bookmarketDB;
```
도서 테이블은 JdbcTemplate을 사용하므로 직접 만들어야 합니다.
`src/main/resources/static/sql/book.sql`을 실행해 테이블과 샘플 도서를 넣어 주세요.
나머지 테이블(회원, 주문, 게시판 등)은 JPA가 실행 시 자동으로 생성합니다 (`ddl-auto=update`).

### 3. 설정 확인
`src/main/resources/application.properties`에서 본인 환경에 맞게 수정합니다.
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookmarketDB
spring.datasource.username=root
spring.datasource.password=1234
```
업로드 이미지는 `C:/upload/` 폴더에 저장되므로 폴더를 미리 만들어 두세요.

### 4. 실행
```bash
./gradlew bootRun      # Windows: gradlew.bat bootRun
```
브라우저에서 **http://localhost:8080/BookMarket** 으로 접속합니다.

### 관리자 계정
처음 실행할 때 관리자 계정이 자동으로 생성됩니다.

| 아이디 | 비밀번호 |
| --- | --- |
| `Admin` | `Admin1234` |

## 프로젝트 구조

```
src/main
├── java/com/springboot
│   ├── config        # Security, 다국어, 리소스, 로깅, 검증 설정
│   ├── controller    # 도서, 장바구니, 주문, 회원, 게시판, 댓글, 리뷰, 마이페이지
│   ├── domain        # 엔티티 및 Form DTO
│   ├── repository    # JdbcTemplate / JPA 저장소
│   ├── service       # 비즈니스 로직
│   ├── validator     # 사용자 정의 검증 (도서 ID, 재고 등)
│   ├── exception     # 사용자 정의 예외
│   ├── interceptor   # 모니터링·감사 인터셉터
│   └── listener      # 세션 종료 시 장바구니 정리
└── resources
    ├── templates     # Thymeleaf 화면 (board, member, module 등)
    ├── static        # CSS, JS, 도서 이미지, SQL 스크립트
    ├── messages      # 다국어 메시지 (ko, en, ja)
    ├── logging       # log4j2.xml
    └── application.properties
```
