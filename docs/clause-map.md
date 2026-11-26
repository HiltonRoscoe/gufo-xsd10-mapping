# XSD 1.0 Second Edition mapped onto XSD 1.1

This item is a mapping. It is not a second schema language. Namespace `https://hiltonroscoe.com/ns/gufo/xsd10#`, prefix `xsd10`. It tracks no single document and its member list is empty. It owns no citation-graph IRIs.

Pinned editions, the bibliographic entries:

- XML Schema Part 1: Structures Second Edition, W3C Recommendation 28 October 2004. File `references/REC-xmlschema-1-20041028.html`.
- XML Schema Part 2: Datatypes Second Edition, W3C Recommendation 28 October 2004. File `references/REC-xmlschema-2-20041028.html`.

Modeled editions, read from the pins and not re-owned:

- `https://hiltonroscoe.com/ns/gufo/xsdstr#` at `8382c64c0db3ab3e34429a59ae107d6497d73014`. Modeled edition: W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012.
- `https://hiltonroscoe.com/ns/gufo/xsddt#` at `2d5a1163de507439da746c42cb012625c5a865ce`. Modeled edition: W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012.

The cited edition and the modeled edition are not the same document, edition, and date. Same edition would be an import only when no owner axiom is false. Here the editions differ, and four owner axioms are false, so the spine does not import either ontology and does not subclass either ontology's classes. A 1.0 class that names a false owner axiom uses `markup:alignsWith`. The property is not redeclared.

## Reference rows

Written before any axiom.

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | Spine, and every reasoned module |
| markup | Import | Spine. `markup:alignsWith` stays in markup |
| citation vocabulary | Import of the citation module only | `ontology/references.ttl`. The reasoned spine does not import it |
| XSD 1.1 structures | Citation, not import, not subclass | `ontology/references.ttl`. Alignment only where an owner axiom is false |
| XSD 1.1 datatypes | Citation, not import, not subclass | `ontology/references.ttl`. Alignment only where an owner axiom is false |
| coverage vocabulary | Not imported | `cov:clauseNumber` is declared on the spine |

## New classes

A 1.0 axiom is false of the 1.1 class. The local class is not a subclass of that class.

| 1.0 clause | Local class | Owner axiom that is false |
|---|---|---|
| Part 2 §2.5.2 | `xsd10:PrimitiveDatatype` categorizes `xsd10:Primitive`. `xsd10:Date`, `xsd10:AnyURI`, and `xsd10:QName` are instances and subclass `xsd10:Primitive` | `xsddt:anyAtomicType` says every primitive datatype is derived from it, and each primitive has `xsddt:baseType xsddt:anyAtomicType`. In 1.0, anySimpleType is the base type of every primitive |
| Part 2 §3.2.9, with the year rule in §3.2.7 and appendix D.3.2 | `xsd10:Date`, `xsd10:DateValue`, `xsd10:YearZeroDate` | `xsddt:date` says year zero is included |
| Part 2 §3.2.17 | `xsd10:AnyURI`, `xsd10:UriReference`, `xsd10:NonUriIri` | `xsddt:anyURI` says it is the primitive datatype of IRIs |
| Part 2 §3.2.18 | `xsd10:QName`, `xsd10:UriNamespaceName`, `xsd10:NonUriIriNamespace` | `xsddt:QName` admits a non-URI IRI under the 1.1-based definitions. `xsddt:NonUriIriNamespaceName` says the 1.0-based QName datatype does not |
| Part 1 §2.2 | `xsd10:SchemaDocumentElement` | `xsdstr:SchemaDocumentElement` says section 1.4 makes the XML edition implementation-defined, and that the element is not fixed to XML 1.1 character rules. Section 2.2 of the Second Edition builds schema documents on XML 1.0 (Second Edition) |

`xsd10:anySimpleTypeBase` is the derivation base in the §2.5.2 axiom. It is not a second ur-type and it is not `xsddt:anySimpleType`. `xsd10:anyAtomicTypeBase` is the base the 1.1 primitives use. It is not `xsddt:anyAtomicType`.

No other primitive is redeclared. `string`, `boolean`, `decimal`, `float`, `double`, `duration`, `dateTime`, `time`, `gYearMonth`, `gYear`, `gMonthDay`, `gDay`, `gMonth`, `hexBinary`, `base64Binary`, and `NOTATION` each carry `xsddt:baseType xsddt:anyAtomicType`. That is the same false axiom, named once on `xsd10:PrimitiveDatatype`. A class per name would be a second datatype language. Their IRIs are not used.

## Use the 1.1 IRI

No stated owner axiom below is false of the 1.0 construct. This mapping does not redeclare the class, does not import the ontology, and does not subclass the class. The clause is this table, not a coverage leaf: an encoded leaf would require the IRI in the reasoned graph, and declaring the class is forbidden.

Structures, stated axioms only:

- `xsdstr:ElementDeclaration`. Powertype of element information items, not an element, nillable, and a type definition that is complex or simple. Substitution-group cardinality is not this row.
- `xsdstr:AttributeDeclaration`, `xsdstr:ComplexTypeDefinition`.
- `xsdstr:SchemaComponent`, `xsdstr:Particle`.
- `xsdstr:ModelGroup` as a compositor of all, one, or a sequence. The all-group maxOccurs constraint is not this row.
- `xsdstr:ModelGroupDefinition`, `xsdstr:AttributeGroupDefinition`, `xsdstr:AttributeUse`.
- `xsdstr:NotationDeclaration`, `xsdstr:Annotation`, `xsdstr:Schema`.
- `xsdstr:SchemaProcessor`, `xsdstr:ConformingProcessor`, `xsdstr:ValidationRun`, `xsdstr:ValidationOutcome`, and the valid and invalid outcomes.

Datatypes, stated axioms only:

- `xsddt:Datatype`, `xsddt:OrdinaryDatatype`, `xsddt:ListDatatype`, `xsddt:UnionDatatype`. A list's derivation base is anySimpleType in both editions.
- `xsddt:Value`, `xsddt:SimpleValue`, `xsddt:AtomicValue`, `xsddt:ListValue`, `xsddt:Literal`.
- `xsddt:FundamentalFacet` and the ordered, bounded, cardinality, and numeric facets.
- Constraining facets whose definitions do not add a 1.1-only condition: length, minLength, maxLength, pattern, enumeration, whiteSpace, the four bounds, totalDigits, fractionDigits. The pattern class records the regular-expression language and does not axiomatize it.
- Ordinary built-ins whose own definition is a restriction of another built-in and does not state the primitive base. `xsddt:integer` is derived from decimal and has no fractional part, which is the 1.0 axiom. The same reading covers the rest of the ordinary tower, including the string restrictions and the two duration restrictions that 1.0 does not have are excluded below.

`xsddt:anyType` is the ur-type of simple and complex values. That sentence is not a false 1.0 axiom. The primitive-base role is not this IRI.

## Recorded leaves

Only a 1.1 construct. There is no 1.0 delta, so there is no local class and no alignment.

| Leaf | Rationale |
|---|---|
| `11s-3.12` | Type alternatives exist only in XSD 1.1 Part 1 section 3.12. The Second Edition has no type-alternative component; its section 3.12 is notation declarations. `xsdstr:TypeAlternative` is not redeclared. The test is XPath 2.0, and this mapping does not import an XPath ontology |
| `11s-3.13` | Assertions exist only in XSD 1.1 Part 1 section 3.13. The Second Edition has no assertion component; its section 3.13 is annotations. `xsdstr:Assertion` is not redeclared |
| `11s-open-content` | Open content and default open content exist only in XSD 1.1. The Second Edition has no open-content property. The structures ontology declares no open-content class, so this mapping does not invent one |
| `11d-anyAtomicType` | `anyAtomicType` exists only in XSD 1.1 Part 2. The Second Edition has no such datatype. The derivation consequence is the encoded §2.5.2 leaf, not a second anyAtomicType class |
| `11d-new-builtins` | `yearMonthDuration`, `dayTimeDuration`, and `dateTimeStamp` exist only in XSD 1.1. The Second Edition has duration and dateTime and no these three ordinary types |
| `11d-4.3.13` | The assertion facet exists only in XSD 1.1. Evaluating it needs XPath 2.0 and the XDM. `https://hiltonroscoe.com/ns/gufo/xdm#` has no repository here and is not imported. `xsddt:AssertionFacet` is not redeclared |
| `11d-explicitTimezone` | The explicitTimezone facet exists only in XSD 1.1. The Second Edition has no such facet. `xsddt:ExplicitTimezoneFacet` is not redeclared |

## Stopped

A 1.0 constraint may be false of the 1.1 component, and the owner class does not state an axiom that can be named. No local class. The IRI is not used for that constraint.

- Part 1 §3.8.6, Schema Component Constraint All Group Limited. Every particle in an all-group has maxOccurs 0 or 1, and the group appears only in the two places that constraint lists. `xsdstr:ModelGroup` states only that a model group is a compositor over particles. It states no maxOccurs axiom.
- Part 1 §3.10 wildcards. The Second Edition namespace constraint is `##any`, `##other`, or a list. XSD 1.1 adds `notNamespace` and `notQName`. `xsdstr:Wildcard` states no namespace-constraint form.
- Part 1 §2.2.2.2 and the `substitutionGroup` property in §3.3. The Second Edition affiliates an element with one substitution group. XSD 1.1 allows a list. `xsdstr:ElementDeclaration` states no substitution-group axiom. The powertype row above does not include this constraint.
- Part 1 §3.11 selectors. The Second Edition selector is a restricted XPath 1.0. `xsdstr:IdentityConstraintDefinition` says the selectors are recorded with the assertion language. It does not state that the selector is XPath 2.0. This mapping does not use that IRI and does not import an XPath ontology.
- Part 2 §3.2.7 `dateTime`, §3.2.10 `gYearMonth`, and §3.2.11 `gYear`. Appendix D.3.2 and the note in §3.2.7 exclude the year field 0000 from these datatypes as well as from date. The owner states "Year zero is included" only on `xsddt:date`. The definitions of `xsddt:dateTime`, `xsddt:gYearMonth`, and `xsddt:gYear` do not say year zero is included. The shared `baseType anyAtomicType` axiom is already named on `xsd10:PrimitiveDatatype`. That does not license a class per name and does not license using these three IRIs.

## Modules

| Module | Role |
|---|---|
| `ontology/foundational.ttl` | Spine. Imports gUFO and markup. No domain class |
| `ontology/foundational-abox.ttl` | Empty spine examples |
| `ontology/deltas.ttl` | The five local classes and the witnesses |
| `ontology/deltas-abox.ttl` | Examples for the competency questions |
| `ontology/alignment.ttl` | The only `markup:alignsWith` triples |
| `ontology/references.ttl` | Citation records. Imports the citation vocabulary |
| `ontology/clauses.ttl` | Leaves |
| `ontology/coverage.ttl` | One registry row per leaf |
| `cq/foundational-cq.ttl` | Competency questions |
