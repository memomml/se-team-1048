# Intent: Rotten Potatoes Community Movie Catalog & Reviews

## Customer Proxy Interview (No Real Names)

| คำถามของทีม | คำตอบของ customer proxy |
| --- | --- |
| ปัญหาหลักในการเลือกหนังตอนนี้คืออะไร | อยากรู้ว่าคนที่ดูแล้วคิดอย่างไร ไม่ใช่ดูแค่ชื่อเรื่องกับ rating |
| ใครเป็นคนใช้งานระบบบ้าง | มีผู้ชมทั่วไป (Moviegoer) ที่เข้ามาดูและเขียนรีวิว กับผู้ดูแลรายการหนัง (Curator) ที่คอยจัดการข้อมูลหนัง |
| ผู้ชมทั่วไปทำอะไรได้บ้าง | ค้นหาและกรองหนังตาม rating, อ่านรีวิว, และเขียนรีวิวให้คะแนนหนังได้ |
| ผู้ดูแลรายการหนังทำอะไรได้บ้าง | เพิ่ม แก้ไข ลบข้อมูลหนัง และดึงข้อมูลหนังเบื้องต้นจากฐานข้อมูลภายนอกมาช่วยกรอก |
| ต้องเชื่อมต่อระบบภายนอกอะไรไหม | อยากให้ดึงข้อมูลหนังจาก TMDb API มาช่วยเติมเรื่องย่อและวันฉายได้ เพื่อลดการพิมพ์เอง |
| ต้องเก็บข้อมูลส่วนตัวหรือรหัสผ่านอะไรบ้าง | ผู้ชมใช้ชื่อแสดงผลและอีเมลสำหรับระบุตัวตนผู้เขียนรีวิว ไม่เก็บข้อมูลอ่อนไหวเกินจำเป็น |
| ถ้ารีวิวซ้ำหรือดึงข้อมูลจากภายนอกไม่สำเร็จจะให้ทำอย่างไร | ยังไม่ได้คิดรายละเอียด |
| ถ้าค้นหาหนังแล้วไม่เจอเรื่องที่ต้องการเลยจะให้เห็นอะไร | ยังไม่ได้คิด |

## Problem
Moviegoers can currently see only basic movie metadata and ratings, making it hard to judge whether a movie is worth watching. At the same time, curators have to enter all movie details manually, which is slow and error-prone.

## Proposed outcome
- Moviegoers can browse, filter, and search movies, read community reviews, and post their own review with a score.
- Curators can add, update, and remove movies, and import movie metadata from an external catalog service.
- The system tracks three core concepts: movies, moviegoers, and reviews, serving two user roles (Moviegoer and Curator) with one external integration (TMDb API).

## Constraints
- Ratings are strictly G, PG, PG-13, R, and NC-17.
- Only minimal user identity (display name and email) is stored; no sensitive personal data.
- Must work cleanly when external services are unavailable.

## Open questions
- What should happen when a moviegoer tries to submit a second review for the same movie?
- What should the user see when a movie search returns no matches or when TMDb API is unreachable?
