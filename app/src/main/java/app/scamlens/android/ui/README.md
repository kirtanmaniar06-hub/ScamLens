# `ui/` Package Boundary

Intended responsibilities per `docs/ARCHITECTURE.md`:

- **Compose Material3 theme & design system:** Accessible components, including high-clarity verdict cards and Saral/elderly mode surfaces.
- **Verdict & Deep View screens:** Plain-language presentation of claim, evidence, contradiction/uncertainty, and safer next step (including `1930` Golden-Hour recovery).
- **User-initiated input surfaces:** Paste/share/screenshot flows and opt-in settings.

No parsing, contradiction rule evaluation, or direct storage/network logic belongs in `ui/`.
