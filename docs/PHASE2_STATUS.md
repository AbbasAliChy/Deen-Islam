# Phase 2 status

- [x] Identified and tested source datasets for complete Quran, six major hadith collections, and Hisnul Muslim dua material.
- [x] Extended Supabase schema for English translations, source IDs and original numbering; migrations applied to the live project.
- [x] Added a batched, re-runnable importer and validation-only mode.
- [x] Added manual GitHub Actions workflow with preflight secret check.
- [ ] Import source content into the live database.

The final write step requires repository Actions secret `SUPABASE_SERVICE_ROLE_KEY`. The connected GitHub CLI integration does not grant permission to inspect or create Actions secrets. Add the key in GitHub repository Settings → Secrets and variables → Actions, then run the workflow from the default branch. See `docs/CONTENT_SOURCES.md` for source/rights caveats before public distribution.
