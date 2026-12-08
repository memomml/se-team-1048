# Product Backlog Review

## 1. Line-by-Line Review Table

| บรรทัดในร่าง (`product-draft.md`) | ปัญหา | ตัดสิน |
| --- | --- | --- |
| 25: `Sad: When no movie matches, return HTTP 404 JSON error.` | ตอบ open question แทนลูกค้า และใช้รายละเอียดเทคนิค (HTTP 404 JSON) แทนสิ่งที่ผู้ใช้เห็น | **แก้**: ถาม customer proxy แล้วแสดงข้อความ `"No movies found"` |
| 27-31: `### Draft Story 3: Register moviegoer profile with OAuth` | ลูกค้าไม่ต้องการ login หรือเก็บข้อมูลส่วนตัวเกินจำเป็น (ขัดกับ Constraint ใน intent) | **ตัด**: เปลี่ยนเป็นสร้าง/ระบุตัวตน `Moviegoer` ด้วยชื่อแสดงผลและอีเมลเท่านั้น |
| 39: `Sad: Submitting an empty comment or duplicate review overwrites the old review silently.` | ตอบ open question แทนลูกค้าว่าจะให้ทับรีวิวเดิมเงียบ ๆ | **แก้**: ถาม customer proxy แล้วกำหนดให้ไม่อนุญาตให้รีวิวซ้ำ และแสดงข้อความแจ้งเตือน |
| 57: `Sad: If TMDb API is unreachable, block movie creation completely.` | ขัดกับ Constraint ใน intent ที่ต้องทำงานได้เมื่อระบบภายนอกล่ม | **แก้**: ให้ Curator กรอกข้อมูลหนังเองได้แม้ TMDb API ใช้งานไม่ได้ |
| 58: `Performance: Import must finish in 1 database query.` | วัดจากโค้ด/DB query ไม่ใช่สิ่งที่ผู้ใช้เห็น (ไม่ Measurable) | **ตัด** |
| 12-19, 41-52: `Browse and filter`, `View movie details`, `Curator adds or edits` | ตรงตาม intent มีบทบาทและ sad path ชัดเจน | **เก็บ** |

## 2. Customer Proxy Confirmation
Customer proxy ยืนยันครบทั้ง 6 เรื่อง และตอบคำถามเปิดดังนี้:
- **รีวิวซ้ำ**: ผู้ชม 1 คน (`Moviegoer`) เขียนรีวิวต่อหนัง 1 เรื่องได้ 1 ครั้ง หากส่งซ้ำให้แจ้งเตือน `"You have already reviewed this movie"`
- **ค้นหาไม่เจอ**: แสดงรายการว่างพร้อมข้อความ `"No movies found"`
- **TMDb API ล่ม**: แสดงข้อความแจ้งเตือนและอนุญาตให้ Curator กรอกข้อมูลเองได้ตามปกติ

## 3. Coverage Check (Slide 25)
- **3 Entities**: `Movie`, `Moviegoer`, `Review`
- **2 User Roles**: `Moviegoer`, `Curator`
- **1 External Integration**: `TMDb API`

## 4. Confirmed Product Backlog (Ordered by Customer Value)

1. **Story 1 (2 pts): Browse and filter movies by rating** — Role: `Moviegoer`, Entity: `Movie`
   - Happy: Selecting a rating shows only movies with that rating.
   - Sad: When no movie has that rating, display `"No movies with this rating"`.
2. **Story 2 (2 pts): Search movies by title** — Role: `Moviegoer`, Entity: `Movie`
   - Happy: Entering a partial title displays matching movies.
   - Sad: When no movie matches, display `"No movies found"`.
3. **Story 3 (2 pts): View movie details and community reviews** — Role: `Moviegoer`, Entities: `Movie`, `Review`
   - Happy: Opening a movie displays metadata, average score, and reviews.
   - Sad: When a movie has no reviews, display `"No reviews yet"`.
4. **Story 4 (3 pts): Post a movie review and score** — Role: `Moviegoer`, Entities: `Moviegoer`, `Movie`, `Review`
   - Happy: Submitting a valid Moviegoer (name, email), score (1–5), and comment saves the review.
   - Sad: Submitting an invalid email, out-of-range score, or duplicate review for the same movie shows a clear error message and does not save.
5. **Story 5 (3 pts): Curator adds or edits a movie** — Role: `Curator`, Entity: `Movie`
   - Happy: Curator adds or updates a movie with valid title, rating, description, and release date.
   - Sad: Blank title, unknown rating, or release year before 1930 is rejected with a validation message.
6. **Story 6 (5 pts): Curator imports movie metadata from TMDb API** — Role: `Curator`, Entity: `Movie`, External: `TMDb API`
   - Happy: Curator searches TMDb by title and pre-fills movie metadata before saving.
   - Sad: When TMDb API is unavailable or returns no match, show a warning and allow manual entry.

## 5. Review of backlog draft 2 (`backlog-draft-2.md`, stories 6a-12)

ทีมตรวจทุกแถวเอง แล้วเติมสองคอลัมน์ขวา (ผู้ช่วยไม่ได้เติมให้)

| บรรทัดในร่าง | ปัญหา | ตัดสิน |
| --- | --- | --- |
| Draft story 6a (#8): Curator searches TMDb by title | ตรงตาม intent แตกมาจาก #6 (5 pts) เหลือ 3 pts มี sad path ครบทั้งไม่พบผลและ TMDb ล่มโดยยังกรอกเองได้ | **เก็บ** (อยู่ Icebox รอ customer proxy ยืนยัน) |
| Draft story 6b (#9): Curator fills the movie form from a TMDb result | Sad path ยังไม่ระบุกรณีข้อมูลจาก TMDb ออกฉายก่อนปี 1930 หรือไม่มี rating | **แก้**: เพิ่มให้ใช้กฎ validation เดียวกับ Story #5 ก่อนบันทึก แล้วเก็บใน Icebox |
| Draft story 7 (#10): Curator removes a movie | ยังมีคำถามเปิดว่าถ้าหนังมีรีวิวแล้วจะลบรีวิวตามไปด้วยหรือห้ามลบ | **เก็บ (รอยืนยัน)**: อยู่ Icebox และถาม customer proxy ตามคำถามด้านล่าง |
| Draft story 8 (#11): Moviegoer edits their own review | ระบบไม่มี login ตาม intent การตรวจสิทธิ์ด้วยอีเมลต้องไม่แสดงอีเมลบนหน้าเว็บ | **เก็บ**: อยู่ Icebox และย้ำ constraint ไม่แสดงอีเมลผู้รีวิวบนหน้าเว็บ |
| Draft story 9 (#12): Moviegoer deletes their own review | ยังไม่ระบุว่าหลังลบรีวิวสุดท้าย หน้าหนังต้องกลับไปแสดง `"No reviews yet"` ให้ตรงกับ Story #3 | **แก้**: เพิ่มเงื่อนไขให้สอดคล้องกับ Story #3 เมื่อไม่มีรีวิวเหลือ แล้วเก็บใน Icebox |
| Draft story 10 (#13): Sort movies by average potato score | มีคำถามเปิดเรื่องหนังที่ไม่มีรีวิว และยังไม่กำหนด tie-breaker เมื่อคะแนนเฉลี่ยเท่ากัน | **แก้**: ถาม customer proxy เรื่องหนังไม่มีรีวิว และกำหนดเรียงตามชื่อเรื่องเมื่อคะแนนเท่ากัน |
| Draft story 11 (#14): Moviegoer sees all reviews they have written | ตรงตาม intent มี sad path ครบ แต่ต้องระวังไม่แสดงอีเมลใน URL | **เก็บ**: อยู่ Icebox และรับอีเมลผ่านฟอร์มโดยไม่เปิดเผยอีเมลผู้ใช้อื่น |
| Draft story 12 (#15): Show the review count on the movie list | ผ่าน SMART (1 pt) และมี sad path `0 reviews` แต่ควรระบุเอกพจน์ `1 review` ด้วย | **แก้**: ระบุ `1 review` สำหรับกรณีมี 1 รีวิว แล้วเก็บใน Icebox |

คำถามที่ต้องถาม customer proxy ก่อนยืนยัน:
- Draft 7: ลบหนังที่มีรีวิวแล้ว ให้ลบรีวิวด้วย หรือห้ามลบ
- Draft 10: หนังที่ยังไม่มีรีวิว ไว้ท้ายสุด หรือแสดง `No score yet`
