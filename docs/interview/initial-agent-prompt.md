
**Agent Prompt: Build the Logical / In-Memory Contact Data Model Library**

You are an expert software engineer specializing in data modeling, standards compliance (IETF RFCs), and clean library design. Build a production-quality library that provides the canonical in-memory and wire-format representation of contact data for a CRM system.

### Goals
- JSContact (RFC 9553) is the **canonical in-memory model**. All internal APIs, storage mappings (in other libraries), and business logic should depend only on these types.
- Provide high-fidelity support for the classic vCard ecosystem so the library can import/export and interoperate:
  - vCard text format (RFC 6350 + updates in RFC 9554 + parameter encoding in RFC 6868)
  - jCard (RFC 7095) — JSON serialization of vCard
  - xCard (RFC 6351) — XML serialization of vCard
- Implement the conversion rules defined in RFC 9555 (JSContact ↔ vCard) so round-trips preserve as much information as possible. Use the escape-hatch mechanisms (`vCardProps` / `vCardParams` and the reverse) for anything that does not map cleanly.
- The library must be free of any persistence, database, SQL, or storage concerns. It is purely in-memory types + codecs + converters.

### Non-Goals
- No MariaDB, SQL, JSONB, repositories, or tenant logic.
- No CardDAV or CalDAV protocol implementation (those will be separate).
- No UI or CRM business objects beyond pure contact data.

### Required Architecture / Layering
Organize the code into clear modules (or packages/namespaces) with these responsibilities:

1. **Core Model**  
   Types that closely follow the JSContact specification (RFC 9553):  
   `Card`, `Name` / `NameComponent`, `Address` / `AddressComponent`, `EmailAddress`, `Phone`, `OnlineService`, `Organization` / `OrgUnit`, `Title`, `Relation` / `RelatedTo`, `Note`, `Anniversary` / `PartialDate` / `Timestamp`, `Media` / `Resource`, `SpeakToAs` (pronouns + grammatical gender), localizations, keywords, personalInfo, etc.  
   Include proper support for multi-valued properties with `pref`, `contexts`, labels, and stable `Id` keys.  
   Support the extensions and richer components introduced or aligned by RFC 9554 (secondary surnames, generation, expanded address components, phonetic, CREATED, GRAMGENDER, PRONOUNS, SOCIALPROFILE, etc.).

2. **JSContact Codec**  
   Clean JSON serialization/deserialization to/from the core model. Prefer standard library JSON facilities. Handle the `@type` property rules and Id constraints correctly.

3. **vCard Codec**  
   Robust parser and serializer for the text format. Correctly handle:  
   - Line folding/unfolding  
   - Parameter escaping per RFC 6868 (`^n`, `^^`, `^'`)  
   - Structured values, groups, pref, language, altid, pid, prop-id, etc.  
   - The updated ADR and N component lists from RFC 9554.

4. **jCard and xCard Codecs**  
   Thin adapters. Convert jCard/xCard ↔ an intermediate vCard-oriented representation (or directly into the conversion layer). Do not let the array-of-arrays or XML shapes leak into the core model.

5. **Conversion Layer**  
   Explicit, well-tested functions implementing RFC 9555 rules in both directions.  
   - Preserve unknown/vendor properties via the defined escape hatches.  
   - Correctly handle ALTID / PROP-ID / PID for matching multi-valued properties and localizations.  
   - Support phonetic (PHONETIC + SCRIPT) and language-tagged values via the localizations mechanism.  
   - Document any intentional lossy conversions.

6. **Supporting Utilities**  
   - Validation (optional strict vs. lenient modes).  
   - Stable identifier generation/preservation.  
   - Helpers for common operations (primary email/phone, display name, etc.) that stay thin.  
   - Clear error/warning types so callers can distinguish parse failures from conversion warnings.

### Quality Requirements
- Idiomatic, readable, and well-structured code in the target language.
- Comprehensive unit tests, including:  
  - Round-trip tests (JSContact → vCard → JSContact and vice versa).  
  - Corpus of real-world and edge-case vCards (folded lines, odd escaping, RFC 9554 extensions, groups, non-ASCII, missing UIDs, etc.).  
  - Examples drawn from the RFCs themselves.  
- Public API documentation (doc comments + a short README) that explains the canonical model, the conversion philosophy, and how to use the codecs.
- No unnecessary external dependencies if the language standard library suffices.
- Thread-safe / immutable-friendly design where practical (especially for the core model objects).

### Deliverables
- Full source tree with the layering described above.
- Build/dependency file appropriate to the language.
- Tests that can be run with a single command.
- README covering: purpose, quick start, mapping decisions, known limitations, and how the library relates to persistence layers.
- Brief summary of any deviations from the RFCs and the rationale.

### Target Language / Stack

Use the house style for JDK 11 code. 

### Additional Constraints

- license is Apache 2 - please import the license doc.
- include read/write utilities - json -> object and vice versa - use jakarta10 jsonb
- Prefer clarity and standards fidelity over cleverness.
- When the RFCs allow multiple valid representations, choose the one that round-trips most cleanly through JSContact and document the choice.

Start by proposing the high-level module structure and the core type definitions, then implement the codecs and converters, then add tests. Ask for clarification only if a critical ambiguity blocks progress.

---


