<div align="center">

# 📔 Oops_Log

**실수(Oops)와 성취(Ooh)를 함께 기록하며 돌아보는 성장 다이어리**

![Java](https://img.shields.io/badge/Java-17-007396?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=flat-square&logo=mariadb&logoColor=white)
![Vue](https://img.shields.io/badge/Vue_3-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)

</div>

<br>

## 📌 이 저장소는

팀 프로젝트(**DevOops 팀 · 5명**)로 만든 Oops_Log를 종료 후 개인 저장소로 옮겨, **제가 맡았던 부분을 다시 읽고 개선해 나가는 곳**입니다.

| 구분 | 내용 |
| --- | --- |
| 프로젝트 기간 | 2025.11 (한화시스템 BEYOND SW 캠프) |
| 팀 구성 | 5명, **팀장** · 백엔드 · 프론트엔드 |
| 팀 원본 | [be19-4th-DevOops-Oops_Log](https://github.com/thdgudtjr0415/be19-4th-DevOops-Oops_Log) |
| 제 기여 이력 | [커밋 보기](https://github.com/thdgudtjr0415/be19-4th-DevOops-Oops_Log/commits?author=thdgudtjr0415) |

<br>

## 🎯 만들려던 것

SNS에는 성공이 가득하고 실수는 숨기게 됩니다. Oops_Log는 실수와 작은 성취를 나란히 기록하고, 나중에 돌아볼 수 있는 공간을 목표로 했습니다.

<br>

## ✨ 주요 기능

| 영역 | 기능 |
| --- | --- |
| 기록 | 실수(Oops) · 성취(Ooh) 기록, 공개 여부 선택, 태그 |
| AI 분석 | 작성한 글을 AI가 분석해 피드백 제공 |
| 소통 | 좋아요, 댓글, 북마크, 팔로우 |
| 돌아보기 | 잔디 달력, 성장 그래프 |
| 운영 | 공지사항, 신고 처리, 관리자 페이지 |
| 회원 | 회원가입, 로그인(JWT), 아이디 · 비밀번호 찾기 |

<br>

## 👤 제가 맡은 부분

| 영역 | 내용 |
| --- | --- |
| Oops · Ooh 기록 | 백엔드 API와 목록 · 작성 · 상세 · 수정 화면 |
| 공지사항 | 백엔드 API와 화면 |
| AI 분석 연결 | **팀원이 만든** AI 분석 기능을 기록 작성 화면에 연결하고, 결과를 기록과 함께 저장 |

> 위 표 밖의 기능(회원 · 인증, 태그, 좋아요, 댓글, 북마크, 팔로우, 신고, 그래프, 배포 환경)은 다른 팀원이 담당했습니다. 상세 화면 안의 일부 기능도 팀원 코드가 함께 있습니다.

<br>

## 🏗️ 구조

### 조회와 변경의 분리

```mermaid
flowchart LR
    C[Vue 3] --> API[Controller]
    API -->|등록 · 수정 · 삭제| CS[Command Service]
    API -->|목록 · 상세 조회| QS[Query Service]
    CS --> JPA[Spring Data JPA]
    QS --> MB[MyBatis Mapper]
    JPA --> DB[(MariaDB)]
    MB --> DB
```

- 데이터를 바꾸는 요청은 JPA, JOIN이 필요한 조회는 MyBatis가 맡습니다.

<br>

## 🔧 개선 기록

프로젝트가 끝난 뒤 고친 내용입니다.

### 비공개 기록이 로그인 없이 조회되던 문제 (2026.12)

[이슈 #1](https://github.com/thdgudtjr0415/Oops_Log/issues/1) · [PR #2](https://github.com/thdgudtjr0415/Oops_Log/pull/2)

**상황**
비공개 기록을 화면에서만 숨기고 있어서, API를 직접 호출하면 로그인 없이도 남의 비공개 글이 조회됐습니다. 프로젝트를 다시 살펴보던 중 AI의 힌트로 발견했고, 로컬에서 재현해 확인했습니다.

**원인**
조회 SQL에 비공개 여부를 거르는 조건이 없었습니다.

**수정**
- 공개 글이거나, 본인 글이거나, 관리자일 때만 조회되도록 서버의 SQL에서 걸렀습니다.
- 목록, 개수, 상세, 단건, 마이페이지 조회에 같은 조건이 필요해, MyBatis `<sql>` 조각 하나로 모아 `<include>` 했습니다.
- 서버를 막자 상세 · 마이페이지 화면이 로그인 토큰을 보내지 않던 문제가 드러나 함께 고쳤습니다.

```xml
<sql id="visibleRecord">
    AND (A.IS_PRIVATE = 'N'
         OR A.USER_ID = #{loginUserId}
         OR EXISTS (SELECT 1 FROM user_auth UA
                     WHERE UA.user_id = #{loginUserId}
                       AND UA.auth_id = 1))  <!-- 1 = ROLE_ADMIN -->
</sql>
```

**확인**

| 상황 | 수정 전 | 수정 후 |
| --- | --- | --- |
| 로그인 없이 Oops 목록 | 22건 (비공개 4건 포함) | 18건 (비공개 0건) |
| 로그인 없이 비공개 글 상세 요청 | 200 | 404 |
| 글쓴이가 본인 비공개 글 열기 | 보임 | 보임 |

비로그인 · 본인 · 관리자 조회를 확인하는 테스트를 추가했습니다. 북마크 · 팔로우 조회와 수정 · 삭제 요청의 권한 검사는 이번 범위에서 확인하지 않았습니다.

<br>

## 🛠️ 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| Backend | Java 17, Spring Boot 3.5, Spring Security(JWT), Spring Data JPA, MyBatis, Redis |
| Database | MariaDB |
| Frontend | Vue 3, Vue Router, Pinia, Axios |
| 배포 (팀원 담당) | Docker, Kubernetes, Jenkins, Argo CD |
| 협업 | Git / GitHub, Notion, Figma, Postman |

<br>

## 🗺️ 설계 자료

팀이 함께 만든 자료입니다.

<details>
<summary><b>물리 모델링 (ERD)</b></summary>
<br>
<img src="./image/erd.png" width="900" alt="ERD">
</details>

<details>
<summary><b>논리 모델링</b></summary>
<br>
<img src="./image/논리.png" width="900" alt="논리 모델링">
</details>

<details>
<summary><b>도메인 모델 (DDD)</b></summary>
<br>
<img src="./image/eventdomainDDD.png" width="900" alt="이벤트 도메인">
<img src="./image/devoopsDDD.png" width="900" alt="Policy-Context">
</details>

<details>
<summary><b>화면 설계 (Figma)</b></summary>
<br>
<img src="./image/figma.png" width="900" alt="Figma">
</details>

<details>
<summary><b>WBS</b></summary>
<br>
<img src="./image/devoopsWBS.png" width="900" alt="WBS">
</details>

<details>
<summary><b>CI/CD 아키텍처</b></summary>
<br>
<img src="./image/cicd아키텍쳐.png" width="900" alt="CI/CD 아키텍처">
</details>

요구사항 명세, 테스트 결과, 파이프라인 스크립트, 팀원 회고는 [팀 원본 README](https://github.com/thdgudtjr0415/be19-4th-DevOops-Oops_Log#readme)에서 볼 수 있습니다.
