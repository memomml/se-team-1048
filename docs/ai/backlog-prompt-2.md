# Prompt for backlog draft 2 (stories 6a-12)

Tool: Claude (Anthropic), 9 Dec 2026. Input: `docs/intent/product.md`, the existing Issues #1-#6 and `docs/ai/backlog-review.md`. No personal data in the prompt.

Draft user stories in the same format as Issues #1-#6 (Connextra, Entities, Role, Acceptance Criteria, Sad paths) so that the backlog reaches at least 12 stories.
- Split #6 (points:5) into stories of 3 points or less.
- Use only the entities, roles and integration in the intent: Movie, Moviegoer, Review; Moviegoer, Curator; TMDb API.
- Do not answer open questions for the customer: write "ask the customer proxy" instead.
- Do not repeat what #1-#5 already cover.
- Estimate points as 1, 2 or 3.
