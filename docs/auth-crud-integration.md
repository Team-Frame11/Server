# Auth / CRUD integration

The merge preserves the committed authentication implementation and the CRUD
implementation from `develop`. It does not include local, uncommitted auth edits.

## Database compatibility

Auth migrations V1–V5 remain unchanged. CRUD's `V2__create_report_tables.sql`
is renamed to `V6__create_report_tables.sql` without changing its SQL, avoiding
the duplicate V2 version. Fresh databases and databases with the auth V1–V5
history use this migration sequence. No running database is modified by the merge.

Before deployment, inspect `flyway_schema_history` on the target database.
If V2 is already `create report tables` from the standalone CRUD branch, stop:
that history conflicts with auth's V2 and needs a separately reviewed data/history
migration. Do not blindly run Flyway repair, delete migration history, or reset
the database. Back up the database before any migration. After V6 is applied,
prefer leaving the additive report tables in place if rolling application code
back; do not drop tables containing user data.

## API compatibility

The auth security configuration protects `/posts` with Bearer authentication.
JWT principals remain Long user IDs, matching the CRUD controllers.
Refresh and logout require `X-Requested-With: XMLHttpRequest`, as in the auth PR.
Refresh-token single-use consumption and logout revocation remain enabled.

Existing CRUD behavior is retained. CRUD ownership checks and response DTOs are
not redesigned by this merge; the controllers currently return entities including
the related User, and post deletion does not check ownership. These require a
separate review before production use.

## Verification

`bash scripts/verify-postgres.sh` runs the test suite against an isolated temporary
PostgreSQL database with Flyway enabled and Hibernate schema validation. The
integration suite checks authentication, refresh rotation, logout revocation,
admin roles, and authenticated user IDs on post/comment creation.
