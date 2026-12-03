# gUFO-XSD 1.0 mapping

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/xsd10#`. Turtle prefix `xsd10`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


Cited editions, pinned in `references/`:

- XML Schema Part 1: Structures Second Edition, W3C Recommendation 28 October 2004 (`references/REC-xmlschema-1-20041028.html`).
- XML Schema Part 2: Datatypes Second Edition, W3C Recommendation 28 October 2004 (`references/REC-xmlschema-2-20041028.html`).

The modeled editions are the XSD 1.1 ontologies named in `docs/clause-map.md`. They are cited and not imported. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is already a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import.

Definitions in the Turtle are original wording. `xsd10:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    Second Edition HTML
ontology/foundational.ttl      Spine. Imports gUFO and markup. No domain class
ontology/foundational-abox.ttl Spine examples. Empty of domain individuals
ontology/deltas.ttl            Local classes where a 1.0 axiom is false of the 1.1 class
ontology/deltas-abox.ttl       Examples of those classes
ontology/alignment.ttl         markup:alignsWith triples
ontology/references.ttl        Citation records. Imports the citation vocabulary
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause map, written before any class
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.

## Event-B

The OWL modules are the whole formalization. No Camille text is added, and no proof obligation is generated.

The closure document for every encoded leaf is `https://hiltonroscoe.com/ns/gufo/xsd10#deltas`. That document imports the spine `https://hiltonroscoe.com/ns/gufo/xsd10#`, gUFO, and `https://hiltonroscoe.com/ns/gufo/markup#`. `gufo-markup` on `main` records that markup stays in OWL and has no Event-B model, so a markup class is not refined here. `markup:alignsWith` and the citation records are not imports. `https://hiltonroscoe.com/ns/gufo/xsdstr#` and `https://hiltonroscoe.com/ns/gufo/xsddt#` stay outside the closure.

Each sentence below was read from the pinned Second Edition at the coverage leaf, then classified by `skills/eventb-spec-reading/SKILL.md` on `main` (the file is absent on this branch). A lexical form and the value it denotes are present together, so the correspondence is a functional link. A processor step whose result is a schema component, an information item, an assessment outcome, a namespace declaration, or a duration names a class this closure does not include. The import that would bring that class in is not added.

| Clause | What the edition states | Why it stays in OWL |
|---|---|---|
| Part 2 §2.5.2 | anySimpleType is the base type of every primitive. A user-derived datatype is a restriction, a list, or a union of datatypes already defined. | Classification. `xsd10:derivesFrom` is functional, and its value `xsd10:anySimpleTypeBase` is part of the datatype. Restriction, list, and union relate datatypes that are present together. A list value's item sequence is a shape of co-existing items. |
| Part 2 §3.2.9, with the year rule in §3.2.7 and appendix D.3.2 | The lexical form 0000 is excluded from date. A timezoned literal denotes a normalized date value whose timezone is the recoverable timezone. | Classification. `xsd10:DateValue` is disjoint from `xsd10:YearZeroDate`. The literal and the normalized value are the two sides of that denotation. The recoverable timezone is a duration, and the duration class is declared in `https://hiltonroscoe.com/ns/gufo/xsddt#`, which this closure does not import. |
| Part 2 §3.2.17 | anyURI is a URI reference as in RFC 2396 amended by RFC 2732. Schema processors leave that value unabsolutized during schema validation. A minimally conforming processor does not check scheme-specific syntax. | The value space is classification: `xsd10:UriReference` is disjoint from `xsd10:NonUriIri`. Absolutization and the scheme check are obligations of a schema processor. The processor and the assessment outcome are declared in `https://hiltonroscoe.com/ns/gufo/xsdstr#`, which this closure does not import. |
| Part 2 §3.2.18 | The namespace name of a QName is an anyURI, and that anyURI is a URI reference. The lexical mapping is defined when a namespace declaration is in scope. | The namespace-name sentence is classification: `xsd10:UriNamespaceName` is disjoint from `xsd10:NonUriIriNamespace`. The in-scope declaration belongs to Namespaces in XML, and the local part is an NCName. This closure imports neither a Namespaces ontology nor an NCName class. |
| Part 1 §2.2 | A schema document and an assessment candidate are well-formed under XML 1.0 (Second Edition). Validation relates an information item to a schema component. | Classification. `xsd10:usesCharacterRules` is functional, and its value is `xsd10:xml10CharacterRules`. The information item, the component, and the later assessment outcome are not classes of this closure. |

The recorded leaves `11s-3.12`, `11s-3.13`, `11s-open-content`, `11d-anyAtomicType`, `11d-new-builtins`, `11d-4.3.13`, and `11d-explicitTimezone` name constructs the Second Edition does not contain, so those leaves have no after-state. The stopped constraints in `docs/clause-map.md` have no local class; the owner class that would carry them is an IRI this ontology does not import.
