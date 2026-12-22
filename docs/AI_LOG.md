# AI_LOG

| Date | Who | Tool | What it produced | How it was verified | Kept or rejected |
|---|---|---|---|---|---|
| 2026-12-22 | Fujimoto301 | Antigravity AI | จัดลำดับขั้นตอนการทำงานให้ (Iteration 1) — แยกขอบเขตงาน Story #5 และเว้น #4 ให้เพื่อนในทีม | ตรวจเทียบเกณฑ์ Week 7 (Slide #48/#49/#52) และ Project Board It-1 | Kept: ลำดับขั้นงาน Story #5 และการเว้น #4 ให้เพื่อน; Modified: ปรับแผนหลัง PR #23 merge เข้า main โดยตัดส่วน foundation ที่ซ้ำออกและต่อยอดบนฐาน PR #23 แทน |
| 2026-12-22 | Fujimoto301 | Antigravity AI | ร่างโค้ด Story #5: `StoredMovie`, เมธอดค้นหา/เรียงใน `MovieRepository`, `MovieService`, `MovieNotFoundException`, `MovieForm`, `ApiExceptionHandler`, `MoviesController`, `CatalogApiController`, Thymeleaf templates (`index`, `new`, `edit`, `show`), `curator_movie_crud.feature`, step defs ใน `MovieSteps.java`, `MovieServiceTest`, `CatalogPagesTest`, `CatalogApiTest` และ `springdoc-openapi-starter-webmvc-ui:3.2.0` (scenario อ้างอิงจาก Acceptance Criteria ใน Issue #5 ที่เขียนไว้ก่อน) | `.\mvnw.cmd -B clean verify` (50 tests, 0 failures, JaCoCo LINE 91.5%, 0 Checkstyle), live H2 smoke test ด้วย `curl.exe` (GET /movies 200, POST /api/movies 201, GET /api/movies/1 200, Swagger UI 200), CI เขียว 2/2 และ peer review PR #24 โดย memomml | Rejected: ร่างรอบแรกที่ซ้ำกับ PR #23 (`MoviegoerEntity`, `MoviegoerRepository`, `ReviewRepository`, `StoredReview` เดิม, Flyway `V2__create_moviegoers.sql`/`V3__create_reviews.sql`, `compose.yaml`, `.env.example`) เพราะชนกับ `V2__add_reviews.sql` ของ PR #23; Modified: เปลี่ยน `MovieService` ให้แปลงเป็น `StoredMovie` เองเพื่อไม่แก้ `MovieEntity` ของ PR #23, คง `findByRating()` เดิมใน `MovieRepository`, แก้ Checkstyle LineLength ใน `MovieSteps.java` จนเหลือ 0 violations; Kept: โค้ด Story #5, templates, API และ tests ที่ผ่าน CI และ peer review |
| 2026-12-22 | Fujimoto301 | Antigravity AI | ร่างข้อความ `README.md` ส่วน Story #5 (ตาราง route, checklist DoD, AI disclosure, โครงสร้าง, ที่มาของเครื่องมือ) และ `docs/AI_LOG.md` | ตรวจทานเทียบกับโครงสร้าง repo จริง, README ของ PR #23 และเกณฑ์เปิดเผย AI (R1) | Rejected: ร่าง README ฉบับแรกที่เขียนทับ README ของ PR #23; Modified: คงเนื้อหา PR #23 ไว้ทั้งหมดแล้วเติมเฉพาะส่วน Story #5 และเติมรายละเอียด Kept/Modified/Rejected ตามจริงใน `docs/AI_LOG.md` |

## Story #5 (PR #24): commit ที่ใช้ผู้ช่วย AI

commit ใน PR #24 ไม่ได้ใส่ trailer `AI-assisted:` ตอน commit จึงเปิดเผยย้อนหลังไว้ที่นี่ (ไม่ rewrite history ของ `main`):

- `8a7a231` — `feat: implement curator movie add and edit (#5) with MVC, REST API, and BDD` — ผู้ช่วยร่างโค้ด, templates, API, `curator_movie_crud.feature`, step defs และ tests
- `4237b97` — `docs: document Story #5 API routes, It-1 status, and AI log` — ผู้ช่วยร่างข้อความ README และ AI_LOG

spec ที่มีอยู่ก่อนร่าง: Acceptance Criteria (Gherkin happy/sad) ใน Issue #5 ซึ่งเขียนไว้ใน Issue ตั้งแต่ It-0 แต่ยังไม่ได้ commit เป็นไฟล์ `.feature` ก่อนให้ผู้ช่วยร่างโค้ด

## Critique of the assistant's draft (Story #5)

1. ร่างแรกสร้าง Flyway `V2__create_moviegoers.sql` ซ้ำเลข version กับ `V2__add_reviews.sql` ของ PR #23 ทำให้แอปเริ่มไม่ได้ (`Found more than one migration with version 2`) จึงตัดส่วน foundation ของร่างทิ้งและต่อยอดบนฐาน PR #23
2. step defs ของ `curator_movie_crud.feature` ทดสอบที่ `MovieCatalog` ในหน่วยความจำ ไม่ได้ผ่าน controller หรือฐานข้อมูลจริง และ `CatalogPagesTest`/`CatalogApiTest` mock `MovieService` ไว้ จึงไม่มี test ใดตรวจ query จริงของ `MovieRepository` (เช่น `findByTitleContainingIgnoreCaseOrderByTitleAsc`) บนฐานข้อมูล
