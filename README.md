# Rotten Potatoes (310-2205 วิศวกรรมซอฟต์แวร์ 2/2569)

![ci](https://github.com/memomml/se-team-1048/actions/workflows/ci.yml/badge.svg)

## Product Vision

- **For** moviegoers and catalog curators
- **Who** want to discover family-appropriate movies quickly with community reviews and maintain accurate movie metadata
- **The** Rotten Potatoes Community Movie Catalog
- **Is** a web-based movie catalog and review application
- **That** lets moviegoers filter/search movies and post 1–5 potato reviews while curators manage movies and import metadata from TMDb API
- **Unlike** static movie lists with only bare age ratings and manual data entry
- **Our product** combines community reviews, rating filters, and external TMDb metadata import without requiring sensitive personal data

## Board

Project board (GitHub Projects): https://github.com/users/memomml/projects/1 · Iteration ปัจจุบัน: **It-1**
Stage: Icebox → Backlog → Started → Finished → Delivered → Accepted

- **Velocity It-0:** **6 points** (Accepted #1, #2, #3 ข้อละ 2 points ผ่าน PR #7)
- **สถานะ It-1:**
  - **#5** `Curator adds or edits a movie` (`points:3`) — `Fujimoto301` (`Delivered`, PR `#24`)
  - **#4** `Post a movie review and score` (`points:3`) — `Kong19565` (`Backlog`)

## สรุปงาน Iteration 0

- **Intent:** `docs/intent/product.md` เขียนจากการสัมภาษณ์ customer proxy และ commit ก่อนร่างใด ๆ (`b214f75`) ตามขั้น inception และ elicitation ใน [1] §7.1–7.3
- **Backlog:** story 13 ข้อ (#1–#5, #8–#15) แบบ Connextra มี Sad paths และ label `points:1/2/3/5` ครอบคลุม entity 3 ตัว (Movie, Moviegoer, Review), บทบาท 2 แบบ (Moviegoer, Curator) และระบบภายนอก 1 ระบบ (TMDb API) · #6 (5 points) แยกเป็น #8 (3) และ #9 (2) แล้วปิด #6 จึงไม่มีข้อใดเกิน 3 points · customer proxy ยืนยัน #1–#6 แล้ว (1 ธ.ค. 2569) ข้อ #8–#15 อยู่ Icebox จนกว่าจะยืนยัน · ทีมตรวจร่าง #8–#15 ทุกแถวใน `docs/ai/backlog-review.md` หัวข้อ 5 แล้วแก้ #9, #12, #13, #15 ตามที่ตัดสิน
- **Feature ที่เขียวใน CI:** `movie_filter.feature`, `movie_search.feature`, `movie_reviews.feature` แต่ละไฟล์มี happy 1 และ sad 1 scenario บน class โดเมน Java ธรรมดา (`Movie`, `MovieCatalog`, `Moviegoer`, `Review`) รูปแบบ scenario ตาม [3]
- **Lo-Fi storyboard:** `docs/lofi/` (`story-1-filter-rating.jpg` #1 กรองหนังตามเรตติ้ง, `story-2-search-title.jpg` #2 ค้นหาตามชื่อ, `story-4-post-review.jpg` #4 เขียนรีวิว, `story-5-curator-add-movie.jpg` #5 ผู้ดูแลเพิ่ม/แก้ไขหนัง)
- **ความเสี่ยง:** ตารางด้านล่างทำตามแบบ risk table ใน [1] §26.4.1 (โอกาส × ผลกระทบ แล้วกำหนด mitigation)
- **Story และ BDD:** การเขียน story, ตรวจ SMART และ Lo-Fi storyboard ตาม [2]

## ความเสี่ยง

| # | ความเสี่ยง | โอกาส | ผลกระทบ | Mitigation | ผู้รับผิดชอบ |
|---|---|---|---|---|---|
| 1 | TMDb API ล่ม เปลี่ยนเงื่อนไข หรือต้องใช้ API key | M | M | story ของ TMDb ทุกข้อมี sad path ให้กรอกเอง, เก็บ key นอก repo, ทดสอบด้วย stub | Kong19565 |
| 2 | customer proxy ไม่ว่างยืนยัน story ทันรอบ | M | H | นัดยืนยันล่วงหน้า บันทึก `Confirmed by:` ทุกครั้ง ข้อที่ยังไม่ยืนยันอยู่ Icebox | memomml |
| 3 | สมาชิกยังใหม่กับ Java 25 / Spring Boot / Cucumber | H | M | pair programming สลับ driver, ทุก PR ต้องมีอีกคน review | Pongkarm |
| 4 | merge conflict หรือ CI แดงใกล้เส้นตาย | M | H | branch ต่อ story, PR เล็ก, merge เมื่อ CI เขียวเท่านั้น | Fujimoto301 |
| 5 | ใช้ AI เขียนโค้ด test หรือ step definition ผิดกติกา | M | H | AI ร่างได้แค่ story และรายการ test case, บันทึกใน `docs/ai/`, review ถามว่า "ใครเขียนบรรทัดนี้" | memomml, Fujimoto301 |
| 6 | เก็บข้อมูลส่วนตัวเกินจำเป็น (อีเมลผู้รีวิว) | L | M | เก็บแค่ชื่อแสดงผลและอีเมลตาม intent, ไม่แสดงอีเมลบนหน้าเว็บ | Kong19565, Pongkarm |

ความเสี่ยงอันดับหนึ่ง: ข้อ 4 (merge conflict หรือ CI แดงใกล้เส้นตาย) เพราะทีมมี 4 คนทำงานขนานกันบน repo เดียว หากไม่แยก branch ต่อ story และไม่ตรวจ CI ก่อน merge จะทำให้ main พังและกระทบการส่งงานตามกำหนด

## การใช้ AI

- Intent และ backlog รอบแรก: `docs/ai/product-prompt.md`, `docs/ai/product-draft.md` ตรวจทุกบรรทัดใน `docs/ai/backlog-review.md`
- Backlog รอบสอง (#8–#15): `docs/ai/backlog-prompt-2.md`, `docs/ai/backlog-draft-2.md` ตรวจใน `docs/ai/backlog-review.md` หัวข้อ 5
- Story ที่ผู้ช่วยร่างมีบรรทัด `Drafted by: assistant` ใน Issue
- โครงตารางความเสี่ยงและหัวข้อ README ผู้ช่วยเสนอ ทีมเลือกและแก้เอง
- step definitions, class โดเมน และ test ใน It-0 สมาชิกเขียนเองทั้งหมด (ผู้ช่วยไม่ร่างโค้ด)
- **Iteration 1 (Story #5):** ใช้ผู้ช่วย AI **จัดลำดับขั้นตอนการทำงานให้** และร่างโค้ด/templates/API/tests ของ Story #5 จาก Acceptance Criteria ใน Issue #5 ที่เขียนไว้ก่อน ตรวจยืนยันด้วย `mvnw -B clean verify` (50 tests, JaCoCo 91.5%, 0 Checkstyle), live H2 smoke test, CI และ peer review ใน PR #24 โดยตัดร่างส่วนที่ซ้ำกับ PR #23 ออกและปรับให้ต่อยอดบนฐาน PR #23 (รายละเอียดสิ่งที่เก็บ/แก้/ตัดออกบันทึกใน `docs/AI_LOG.md`)

## อ้างอิง

1. R. S. Pressman and B. R. Maxim, *Software Engineering: A Practitioner's Approach*, 9th ed. New York: McGraw-Hill Education, 2020, ch. 7 "Understanding Requirements" (§7.1–7.3) and ch. 26 "Risk Management" (§26.4.1 Developing a Risk Table).
2. A. Fox and D. Patterson, *Engineering Software as a Service: An Agile Approach Using Cloud Computing*, 2nd ed. Strawberry Canyon LLC, ch. "Requirements: Behavior-Driven Design and User Stories".
3. Cucumber, "Gherkin Reference," cucumber.io/docs/gherkin/reference.

## Definition of Done (Iteration 1)

ทุก Story ที่จะย้ายเข้า **Accepted** ใน Iteration 1 ต้องผ่านครบทุกข้อ:

1. **Acceptance test (BDD):** มีไฟล์ `.feature` (Gherkin) ครอบคลุมอย่างน้อย happy path 1 และ sad path 1 และรันเขียวใน CI
2. **Persistence & Migration:** ข้อมูลหลักเก็บผ่าน JPA entity ที่มีความสัมพันธ์ (เช่น `MovieEntity` 1:N `ReviewEntity`) และจัดการ schema ด้วย Flyway migration (`V1__...`, `V2__...`) โดยเปิด `ddl-auto=validate`
3. **Environment & Secrets:** มี `compose.yaml` (PostgreSQL 17) และ `.env.example` สำหรับตั้งค่าบนเครื่องใหม่ และต้องไม่ commit ไฟล์ `.env` (อยู่ใน `.gitignore`)
4. **Quality Gates:** `./mvnw -B verify` เขียวทั้งบนเครื่องและ GitHub Actions CI (รวม Testcontainers PostgreSQL, JaCoCo coverage ≥ 60%, และ 0 Checkstyle violations บนไฟล์ที่เพิ่ม/แก้ไข)
5. **Code Review:** เปิด Pull Request จาก branch ต่อ story และได้รับการ review/approve จากสมาชิกในทีมอย่างน้อย 1 คนก่อน merge เข้า `main`
6. **เปิดเผยการใช้ AI (AI Disclosure):** บันทึกการใช้ AI ใน `docs/AI_LOG.md` / `docs/ai/` และสมาชิกในทีมตรวจรับผิดชอบทุกบรรทัดที่นำมาใช้จริง
7. **Product Owner ยอมรับ:** ผลลัพธ์ตรงตาม acceptance criteria ใน Story และผ่านการยืนยัน/ตรวจรับจาก customer proxy แล้ว
8. **อัปเดตบอร์ด:** ย้ายการ์ด Story บน [Project Board](https://github.com/users/memomml/projects/1) ให้ตรงสถานะจริง (Started → Finished → Delivered → Accepted)

**Checklist 9 ข้อ (Slide #49 — *story ที่ครบทุกช่องจึงย้ายไป Accepted ได้*):**

- [x] scenario happy, sad เขียว (`#1`, `#2`, `#3`, `#5` ผ่านใน Cucumber; `#4` รอเพื่อนทำต่อ)
- [x] มี test ใหม่ (JPA/Flyway repository tests จาก PR `#23`, `MovieServiceTest`, `CatalogPagesTest`, `CatalogApiTest`, `PostgresContainerTest`)
- [x] CI เขียว (GitHub Actions รัน `./mvnw -B verify`)
- [x] coverage ผ่าน gate (JaCoCo LINE ≥ 60% แบบ `haltOnFailure=true`)
- [x] เปิดเผยการใช้ AI (บันทึกในหัวข้อ `การใช้ AI` และ `docs/AI_LOG.md`)
- [ ] Product Owner ยอมรับ (รอ PO ตรวจรับงานรอบ It-1 ก่อนย้ายไป `Accepted`)
- [x] ผู้อื่น review (PR `#23` ผ่าน review จาก `Kong19565` และ PR `#24` ผ่าน review จาก `memomml` แล้ว)
- [x] บอร์ดเป็นปัจจุบัน (ย้าย `#5` เป็น `Delivered` และคง `#4` ใน `Backlog`)
- [x] รหัสผ่านใน `.env` (`.env` อยู่ใน `.gitignore`, มี `.env.example` และ `compose.yaml` อ่าน `${DB_PASSWORD}`)

## เส้นทาง Web MVC และ REST API (Story #5)

| ประเภท | Method & Path | หน้าที่ |
|---|---|---|
| Web MVC | `GET /` | Redirect ไปยัง `/movies` |
| Web MVC | `GET /movies` (`?rating=`, `?q=`) | แสดงรายการ กรองตามเรตติ้ง และค้นหาตามชื่อหนัง |
| Web MVC | `GET /movies/new` | ฟอร์มเพิ่มหนังใหม่ |
| Web MVC | `POST /movies` | ตรวจสอบข้อมูลและบันทึกหนังใหม่ (validation error จะแสดงกลับที่ฟอร์ม) |
| Web MVC | `GET /movies/{id}` | หน้ารายละเอียดหนัง (ส่วนรีวิวจะเพิ่มใน Story #4) |
| Web MVC | `GET /movies/{id}/edit` | ฟอร์มแก้ไขหนังที่มีข้อมูลเดิม |
| Web MVC | `POST /movies/{id}` | ตรวจสอบข้อมูลและอัปเดตหนัง |
| REST API | `GET /api/movies` (`?rating=`, `?q=`) | คืนรายการหนังเป็น JSON |
| REST API | `GET /api/movies/{id}` | คืนรายละเอียดหนัง 1 เรื่อง หรือ `404` Problem Details |
| REST API | `POST /api/movies` | สร้างหนังใหม่ คืน `201 Created` พร้อม `Location` หรือ `400` |
| REST API | `PUT /api/movies/{id}` | แก้ไขหนัง คืน `200 OK`, `400`, หรือ `404` |
| OpenAPI | `GET /swagger-ui/index.html`, `/v3/api-docs` | เอกสาร API อัตโนมัติ (Springdoc OpenAPI) |

## วิธีรันจาก clone ใหม่ (Run from a clean clone)

ต้องมี **JDK 25** (`java -version`) และ **Docker Desktop / Docker Engine** (สำหรับฐานข้อมูล PostgreSQL)

```bash
# 1. Clone repo และสร้างไฟล์ตั้งค่าจากตัวอย่าง (ห้าม commit .env)
git clone https://github.com/memomml/se-team-1048.git
cd se-team-1048
cp .env.example .env

# 2. รันฐานข้อมูล PostgreSQL 17 ด้วย Docker Compose (อ่านค่าจาก .env อัตโนมัติ)
docker compose up -d

# 3. Build, รัน test ทั้งหมด (รวม Flyway + JPA + Testcontainers), JaCoCo และ Checkstyle
./mvnw -B verify      # macOS / Linux
mvnw.cmd -B verify    # Windows
```

**4. ส่งค่า `.env` ให้ Spring Boot แล้วรันแอป (เชื่อมต่อ PostgreSQL 17 แทน H2 ในหน่วยความจำ):**

> Spring Boot ไม่อ่านไฟล์ `.env` เองโดยตรง ต้องโหลดเข้า environment variable ก่อนรัน `spring-boot:run` มิฉะนั้นแอปจะ fallback ไปใช้ H2 ในหน่วยความจำ

- **macOS / Linux / Git Bash (`bash`):**

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

- **Windows (`PowerShell`):**

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#].*=' } | ForEach-Object {
  $name, $value = $_ -split '=', 2
  [Environment]::SetEnvironmentVariable($name.Trim(), $value.Trim(), 'Process')
}
.\mvnw.cmd spring-boot:run
```

> หมายเหตุ: หากรัน `./mvnw -B verify` บนเครื่องที่ไม่มี Docker จะรัน unit/Cucumber/H2 `@DataJpaTest` ผ่านทั้งหมด และข้าม `PostgresContainerTest` อัตโนมัติ (`disabledWithoutDocker = true`) โดย GitHub Actions CI จะรัน `PostgresContainerTest` กับ PostgreSQL 17 จริงทุกครั้งที่ push/PR

## วิธี build

How to build. Requires JDK 25 (check with `java -version`).

```bash
./mvnw -B verify      # macOS / Linux
mvnw.cmd -B verify    # Windows
```

## โครงสร้าง

Project structure.

```
.devcontainer/devcontainer.json          ตั้งค่า Dev Container / Codespaces (JDK 25)
.github/workflows/ci.yml                 CI: build + test + coverage + Testcontainers ทุกครั้งที่ push
.mvn/wrapper/, mvnw, mvnw.cmd            Maven Wrapper (ไม่ต้องติดตั้ง Maven เอง)
compose.yaml                             PostgreSQL 17 สำหรับพัฒนาบนเครื่อง
.env.example                             ตัวอย่าง environment variables (คัดลอกเป็น .env, ห้าม commit)
docs/                                    intent, backlog review, lo-fi storyboards, AI logs
pom.xml                                  ไฟล์ build: Java 25, Spring Boot 4.1.2, JPA, Flyway, JaCoCo, Checkstyle
src/main/java/.../domain/                class โดเมน (Movie, MovieCatalog, Moviegoer, Review)
src/main/java/.../persistence/           JPA entities (MovieEntity, ReviewEntity), StoredMovie, MovieRepository
src/main/java/.../service/               MovieService และ MovieNotFoundException
src/main/java/.../web/                   MoviesController, CatalogApiController, MovieForm, ApiExceptionHandler
src/main/resources/db/migration/         Flyway SQL migrations (V1__create_movies.sql, V2__add_reviews.sql)
src/main/resources/templates/movies/     Thymeleaf templates (index, new, edit, show)
src/test/java/.../persistence/           @DataJpaTest (H2) และ PostgresContainerTest (PostgreSQL 17)
src/test/resources/features/             Gherkin feature files (Cucumber BDD, รวม curator_movie_crud.feature)
```

## ที่มาของเครื่องมือ

Where the tools come from. ทุกรายการดาวน์โหลดจากผู้พัฒนาโดยตรงผ่าน HTTPS (checked 6 Nov 2026).

| เครื่องมือ (tool) | ผู้ดูแล (maintainer) | แหล่ง (source) |
|---|---|---|
| JDK 25 Eclipse Temurin | Eclipse Adoptium | adoptium.net; Windows `winget install EclipseAdoptium.Temurin.25.JDK`; macOS `brew install --cask temurin@25` |
| Git | Git project, Git for Windows | git-scm.com (macOS: Xcode Command Line Tools) |
| IntelliJ IDEA (free, unified since 2025.3) | JetBrains | jetbrains.com/idea |
| Apache Maven 3.9.11 | Apache Software Foundation | `mvnw` downloads it from repo.maven.apache.org and checks the SHA-256 pinned in `.mvn/wrapper/maven-wrapper.properties` |
| Spring Boot 4.1.2, JUnit 6.0.3, AssertJ 3.27.7, Mockito 5.23.0, JaCoCo 0.8.14, maven-checkstyle-plugin 3.6.0 | Spring team (Broadcom), JUnit, AssertJ, Mockito, EclEmma, Apache Maven, Checkstyle | Maven Central, versions from the Spring Boot BOM (`./mvnw dependency:tree`) |
| Flyway & `flyway-database-postgresql` | Redgate Software | Maven Central (Spring Boot BOM) |
| H2 Database Engine | H2 Group | Maven Central (Spring Boot BOM) — ใช้สำหรับ default dev/test |
| PostgreSQL 17 (`postgres:17-alpine`) & PostgreSQL JDBC Driver | PostgreSQL Global Development Group | hub.docker.com/_/postgres และ Maven Central (Spring Boot BOM) |
| Springdoc OpenAPI 3.2.0 (`springdoc-openapi-starter-webmvc-ui`) | Springdoc team | Maven Central (`org.springdoc`) |
| Testcontainers (`testcontainers-junit-jupiter`, `testcontainers-postgresql`, `spring-boot-testcontainers`) | AtomicJar / Docker | Maven Central (Spring Boot BOM) |
| GitHub Actions `actions/checkout@v7`, `actions/setup-java@v6`, `actions/upload-artifact@v7` | GitHub | github.com/actions |
| Dev container `mcr.microsoft.com/devcontainers/java:25`; VS Code extensions Extension Pack for Java (Microsoft), Spring Boot Tools (VMware), Cucumber (Cucumber) | Microsoft, VMware, Cucumber | mcr.microsoft.com, marketplace.visualstudio.com |

ถ้าเพิ่ม dependency ใหม่ ให้ตรวจผู้ดูแลและแหล่งแบบเดียวกัน แล้วบันทึกใน `docs/L1.md` (Before adding a dependency, check its maintainer and source the same way and record it.)
