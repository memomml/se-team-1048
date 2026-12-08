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

Project board (GitHub Projects): https://github.com/users/memomml/projects/1 · Iteration ปัจจุบัน: **It-0**
Stage: Icebox → Backlog → Started → Finished → Delivered → Accepted

Velocity It-0: **6 points** (Accepted #1, #2, #3 ข้อละ 2 points ผ่าน PR #7)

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
- step definitions, class โดเมน และ test สมาชิกเขียนเองทั้งหมด (ผู้ช่วยไม่ร่างโค้ด)

## อ้างอิง

1. R. S. Pressman and B. R. Maxim, *Software Engineering: A Practitioner's Approach*, 9th ed. New York: McGraw-Hill Education, 2020, ch. 7 "Understanding Requirements" (§7.1–7.3) and ch. 26 "Risk Management" (§26.4.1 Developing a Risk Table).
2. A. Fox and D. Patterson, *Engineering Software as a Service: An Agile Approach Using Cloud Computing*, 2nd ed. Strawberry Canyon LLC, ch. "Requirements: Behavior-Driven Design and User Stories".
3. Cucumber, "Gherkin Reference," cucumber.io/docs/gherkin/reference.

## วิธี build

How to build. Requires JDK 25 (check with `java -version`).

```bash
./mvnw -B verify      # macOS / Linux
mvnw.cmd -B verify    # Windows
```

## โครงสร้าง

Project structure.

```
.devcontainer/devcontainer.json   ตั้งค่า Dev Container / Codespaces (JDK 25)
.github/workflows/ci.yml          CI: build + test + coverage ทุกครั้งที่ push
.mvn/wrapper/, mvnw, mvnw.cmd     Maven Wrapper (ไม่ต้องติดตั้ง Maven เอง)
docs/L1.md                        lab passport ของ L1 ที่ต้องกรอก
docs/AI_LOG.md                    บันทึกการใช้ AI
pom.xml                           ไฟล์ build: Java 25, Spring Boot 4.1.2, JaCoCo, Checkstyle
src/main/java/.../Greeting.java   class ตัวอย่างให้ build เขียวตั้งแต่วันแรก
src/test/java/.../GreetingTest.java  test ตัวอย่าง (JUnit 6 + AssertJ)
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
| GitHub Actions `actions/checkout@v7`, `actions/setup-java@v6`, `actions/upload-artifact@v7` | GitHub | github.com/actions |
| Dev container `mcr.microsoft.com/devcontainers/java:25`; VS Code extensions Extension Pack for Java (Microsoft), Spring Boot Tools (VMware), Cucumber (Cucumber) | Microsoft, VMware, Cucumber | mcr.microsoft.com, marketplace.visualstudio.com |

ถ้าเพิ่ม dependency ใหม่ ให้ตรวจผู้ดูแลและแหล่งแบบเดียวกัน แล้วบันทึกใน `docs/L1.md` (Before adding a dependency, check its maintainer and source the same way and record it.)
