package com.hiltonroscoe.gufo.xsd10mapping;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.ReferenceAudit;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import com.hiltonroscoe.gufo.harness.html.ProvisionExtractor;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The spine declares no domain class. Deltas name the 1.0 axioms that are
 * false of an XSD 1.1 class. Those ontologies are cited and not imported.
 */
class FoundationalGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xsd10#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final String XSDSTR = "https://hiltonroscoe.com/ns/gufo/xsdstr#";
    private static final String XSDDT = "https://hiltonroscoe.com/ns/gufo/xsddt#";
    private static final String COVERAGE = "https://hiltonroscoe.com/ns/gufo/coverage#";
    private static final List<String> REQUIRED_CQ = List.of(
            "imports-gufo",
            "imports-markup",
            "primitive-categorizes",
            "date-subclasses-primitive",
            "date-is-type",
            "date-derives-from-simple",
            "date-aligns",
            "anyuri-aligns",
            "qname-aligns",
            "primitive-aligns",
            "schema-element-aligns",
            "sample-date-value",
            "disjoint-year-zero",
            "disjoint-iri",
            "disjoint-namespace",
            "inconsistent-year-zero",
            "inconsistent-atomic-base",
            "inconsistent-xml11-rules");
    private static final List<String> FORBIDDEN_IMPORTS = List.of(XSDSTR, XSDDT, COVERAGE);
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern LEAF = Pattern.compile("isLeaf(?:\\s*>)?\\s+true");
    private static final ProvisionExtractor.Conformance CONFORMANCE =
            "iso".equals("w3c")
                    ? ProvisionExtractor.Conformance.ISO
                    : ProvisionExtractor.Conformance.RFC_2119;

    @Test
    void spinePassesTheGlobalGate() throws Exception {
        var spine = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"));
        var reasoned = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"),
                ROOT.resolve("ontology/deltas.ttl"),
                ROOT.resolve("ontology/deltas-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"),
                ROOT.resolve("ontology/deltas.ttl"),
                ROOT.resolve("ontology/deltas-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"),
                ROOT.resolve("ontology/references.ttl"));
        assertEquals(0, PublicationTransform.countSpecQuotes(NS + "specQuote", files));
        assertEquals(0, domainClassCount(spine));
        assertSpineImports();
        assertNoForbiddenImport(reasoned);
        assertNoSubclassOfOwner(files);
        assertAlignsWithIsNotRedeclared(files);
        assertCitationModuleImportsCitation();
        assertFalse(Files.exists(ROOT.resolve("ontology/smoke-test.ttl")));

        var editions = editionFiles();
        String clauses = Files.readString(ROOT.resolve("ontology/clauses.ttl"), StandardCharsets.UTF_8);
        if (LEAF.matcher(clauses).find()) {
            assertFalse(editions.isEmpty(), "a clause leaf requires a pinned edition in references/");
        }
        String manifest = editionManifest(editions);
        assertEquals(manifest, editionManifest(editions), "re-extracting the pinned edition changed the manifest");
        assertEquals(readIfExists(ROOT.resolve("ontology/extracted-manifest.txt")), manifest,
                "ontology/extracted-manifest.txt");
        String provisions = provisionsTable(editions);
        assertEquals(provisions, provisionsTable(editions), "re-extracting the pinned edition changed the provisions");
        assertEquals(readIfExists(ROOT.resolve("ontology/provisions.tsv")), provisions,
                "ontology/provisions.tsv");

        var cqs = CqCatalog.read(ROOT.resolve("cq/foundational-cq.ttl"));
        var ids = cqs.stream().map(CqSpec::id).toList();
        for (String id : REQUIRED_CQ) {
            assertTrue(ids.contains(id), ids.toString());
        }
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = sibling("gufo-markup", "ontology", "foundational.ttl");
        Path citation = sibling("gufo-citation", "ontology", "gufo-citation.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling ontology is required and was not found: " + citation);

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var support = List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation),
                new SupportOntology(NS + "deltas", ROOT.resolve("ontology/deltas.ttl")));
        var violations = ReferenceAudit.check(NS, files, support);
        assertTrue(violations.isEmpty(), violations.toString());

        var gate = new Gate(NS, files, support, List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static void assertSpineImports() throws Exception {
        String spine = Files.readString(ROOT.resolve("ontology/foundational.ttl"), StandardCharsets.UTF_8);
        int start = spine.indexOf("owl:imports");
        int end = spine.indexOf(";", start);
        String imports = spine.substring(start, end);
        assertTrue(imports.contains("<http://purl.org/nemo/gufo#>"), imports);
        assertTrue(imports.contains("<" + MARKUP + ">"), imports);
        assertFalse(imports.contains(XSDSTR), imports);
        assertFalse(imports.contains(XSDDT), imports);
        assertFalse(imports.contains(CITATION), imports);
        assertFalse(imports.contains(COVERAGE), imports);
    }

    private static void assertNoForbiddenImport(List<Path> files) throws Exception {
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : FORBIDDEN_IMPORTS) {
                assertFalse(text.contains("owl:imports <" + iri + ">"),
                        file.getFileName() + " imports " + iri);
            }
            assertFalse(text.contains("owl:imports <" + CITATION + ">"),
                    file.getFileName() + " imports the citation vocabulary");
        }
    }

    private static void assertNoSubclassOfOwner(List<Path> files) throws Exception {
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains("rdfs:subClassOf xsddt:"), file.getFileName().toString());
            assertFalse(text.contains("rdfs:subClassOf xsdstr:"), file.getFileName().toString());
            assertFalse(text.contains("rdfs:subClassOf <" + XSDDT), file.getFileName().toString());
            assertFalse(text.contains("rdfs:subClassOf <" + XSDSTR), file.getFileName().toString());
            assertFalse(text.contains("xsd10:classifies"), file.getFileName().toString());
        }
    }

    private static void assertAlignsWithIsNotRedeclared(List<Path> files) throws Exception {
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains("alignsWith a owl:"), file.getFileName().toString());
        }
        String alignment = Files.readString(ROOT.resolve("ontology/alignment.ttl"), StandardCharsets.UTF_8);
        assertTrue(alignment.contains("markup:alignsWith"), alignment);
        assertTrue(alignment.contains("Year zero is included"), alignment);
        assertTrue(alignment.contains("The primitive datatype of IRIs"), alignment);
        assertTrue(alignment.contains("Every primitive datatype is derived from it"), alignment);
        assertTrue(alignment.contains("implementation-defined"), alignment);
    }

    private static void assertCitationModuleImportsCitation() throws Exception {
        String references = Files.readString(ROOT.resolve("ontology/references.ttl"), StandardCharsets.UTF_8);
        assertTrue(references.contains("owl:imports <" + CITATION + ">"), references);
        assertFalse(references.contains("owl:imports <" + XSDSTR + ">"), references);
        assertFalse(references.contains("owl:imports <" + XSDDT + ">"), references);
        assertTrue(references.contains("Year zero is included"), references);
        assertTrue(references.contains("Every primitive datatype is derived from it"), references);
    }

    private static int domainClassCount(List<Path> files) {
        int count = 0;
        for (Path file : files) {
            Model model = ModelFactory.createDefaultModel();
            model.read(file.toUri().toString(), "TTL");
            ResIterator classes = model.listSubjectsWithProperty(RDF.type, OWL.Class);
            while (classes.hasNext()) {
                var resource = classes.next();
                if (resource.isURIResource() && resource.getURI().startsWith(NS)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static Path sibling(String repo, String... rest) {
        Path path = ROOT.resolve("..").resolve(repo);
        for (String segment : rest) {
            path = path.resolve(segment);
        }
        return path.normalize();
    }

    private static List<Path> editionFiles() throws Exception {
        Path references = ROOT.resolve("references");
        if (!Files.isDirectory(references)) {
            return List.of();
        }
        try (var walk = Files.walk(references)) {
            return walk.filter(Files::isRegularFile)
                    .filter(FoundationalGateTest::isEdition)
                    .sorted()
                    .toList();
        }
    }

    private static boolean isEdition(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".html")
                || name.endsWith(".htm")
                || name.endsWith(".xhtml")
                || name.endsWith(".xml")
                || name.endsWith(".txt");
    }

    private static String editionManifest(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            var manifest = extract(file);
            out.append("FILE ").append(ROOT.relativize(file).toString().replace('\\', '/')).append('\n');
            out.append("SECTIONS\n");
            for (var section : manifest.sections()) {
                out.append(section.id()).append('\t')
                        .append(section.parentId() == null ? "" : section.parentId()).append('\t')
                        .append(oneLine(section.title())).append('\n');
            }
            out.append("PRODUCTIONS\n");
            for (var production : manifest.productions()) {
                out.append(production.id()).append('\t')
                        .append(production.name()).append('\t')
                        .append(production.sectionId()).append('\n');
            }
            out.append("PROVISIONS\n");
            out.append(ProvisionExtractor.requirementsTable(manifest));
        }
        return out.toString();
    }

    private static String provisionsTable(List<Path> editions) throws Exception {
        var out = new StringBuilder();
        for (Path file : editions) {
            out.append(ProvisionExtractor.requirementsTable(extract(file)));
        }
        return out.toString();
    }

    private static ProvisionExtractor.Manifest extract(Path file) throws Exception {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".txt")) {
            return ProvisionExtractor.extractText(text, CONFORMANCE);
        }
        return ProvisionExtractor.extractHtml(text, CONFORMANCE);
    }

    private static String oneLine(String text) {
        return text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    private static String readIfExists(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            return "";
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }
}
