package app.rolemap.service;

import app.rolemap.api.AnalysisModels.AnalysisReport;
import app.rolemap.api.AnalysisModels.AnalysisRequest;
import app.rolemap.api.AnalysisModels.LearningStep;
import app.rolemap.api.AnalysisModels.RequirementResult;
import app.rolemap.api.AnalysisModels.ResourceLink;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class RoleAnalysisService {
    private static final Pattern SENTENCE_SPLIT = Pattern.compile("(?<=[.!?])\\s+|\\R+");
    private static final Pattern TOKEN_EDGE = Pattern.compile("(?i)(?<![\\p{L}\\p{N}])%s(?![\\p{L}\\p{N}])");

    private record Skill(String name, List<String> aliases, String objective, String practice, String milestone,
                         String time, List<ResourceLink> resources) {}

    private static final List<Skill> SKILLS = List.of(
        skill("Java", List.of("java", "core java", "jdk"), "Learn variables, control flow, methods, and classes.", "Write a small command-line program that validates and summarizes a list of records.", "A working Java CLI project with a README.", "1–2 weeks", javaResources()),
        skill("Object-oriented programming", List.of("object-oriented programming", "object oriented programming", "oop", "inheritance", "polymorphism", "encapsulation"), "Understand classes, interfaces, composition, inheritance, and encapsulation.", "Model a small library or booking domain with well-named classes and interfaces.", "A short class diagram and a few working domain behaviors.", "4–7 days", List.of(resource("Java object-oriented programming", "Dev.java", "https://dev.java/learn/", "Tutorials", "Beginner", "Free"))),
        skill("Data structures & algorithms", List.of("data structures", "algorithms", "dsa", "time complexity", "big o"), "Practice arrays, maps, sets, sorting, searching, and basic complexity analysis.", "Solve a small set of problems and explain the time and space cost of each solution.", "A repository of solutions with short complexity notes.", "2–4 weeks", List.of(resource("Java collections and language tutorials", "Dev.java", "https://dev.java/learn/", "Tutorials", "Beginner", "Free"))),
        skill("Spring Boot", List.of("spring boot", "spring framework", "spring mvc"), "Learn dependency injection, controllers, services, configuration, and validation.", "Build a small CRUD API with a service layer and request validation.", "A runnable Spring Boot API with a clear README.", "1–2 weeks", springResources()),
        skill("REST APIs", List.of("rest api", "rest apis", "restful", "http api", "web api", "api design"), "Understand HTTP methods, status codes, JSON, validation, and error responses.", "Design endpoints for a small resource and try them with an API client.", "An API with documented request and response examples.", "4–7 days", List.of(resource("Building a RESTful web service", "Spring", "https://spring.io/guides/gs/rest-service", "Guided tutorial", "Beginner", "Free"))),
        skill("SQL", List.of("sql", "relational database", "database queries", "database design"), "Learn tables, keys, filtering, joins, aggregation, and transactions.", "Create a small schema and answer practical questions with joins and aggregates.", "A schema file plus example queries and sample data.", "1–2 weeks", sqlResources()),
        skill("PostgreSQL", List.of("postgresql", "postgres"), "Practice relational modeling and SQL using PostgreSQL.", "Model the data for a small application and write queries for its dashboard.", "A PostgreSQL schema with constraints and useful queries.", "4–7 days", sqlResources()),
        skill("MySQL", List.of("mysql"), "Practice relational modeling, joins, and indexes with MySQL.", "Create a small schema and query it from a Java application.", "A documented database schema and Java connection example.", "4–7 days", sqlResources()),
        skill("Git", List.of("git", "github", "version control", "pull requests"), "Learn commits, branches, merges, and collaborative review.", "Use feature branches and write clear commit messages for a small project.", "A public repository with a readable commit history.", "2–4 days", List.of(resource("Pro Git book", "Git SCM", "https://git-scm.com/book/en/v2", "Book", "Beginner", "Free"))),
        skill("Testing", List.of("unit testing", "integration testing", "junit", "automated testing", "test automation", "testing", "tests"), "Learn how to test behavior, edge cases, and service interactions.", "Add unit tests for business rules and an integration test for one API flow.", "A project with useful, repeatable tests.", "4–7 days", springResources()),
        skill("Docker", List.of("docker", "containers", "containerization"), "Understand images, containers, ports, and environment configuration.", "Containerize a small service and run it with its database locally.", "A Dockerfile and a repeatable local run command.", "3–5 days", List.of(resource("Docker getting started", "Docker Docs", "https://docs.docker.com/get-started/", "Guided tutorial", "Beginner", "Free"))),
        skill("JavaScript", List.of("javascript", "ecmascript"), "Learn functions, objects, arrays, modules, and asynchronous requests.", "Build a small browser interface that calls a JSON API.", "A deployed mini app with a few interactive flows.", "1–2 weeks", List.of(resource("JavaScript Guide", "MDN", "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide", "Documentation", "Beginner", "Free"))),
        skill("TypeScript", List.of("typescript"), "Add static types to JavaScript data, functions, and components.", "Convert a small API client to TypeScript and model its response types.", "A small typed frontend with no implicit any values.", "4–7 days", List.of(resource("TypeScript Handbook", "TypeScript", "https://www.typescriptlang.org/docs/handbook/intro.html", "Documentation", "Beginner", "Free"))),
        skill("React", List.of("react", "react.js", "reactjs"), "Learn components, props, state, forms, and data fetching.", "Create a role analysis screen with forms and reusable report components.", "A responsive React interface connected to an API.", "1–2 weeks", List.of(resource("Learn React", "React", "https://react.dev/learn", "Interactive tutorial", "Beginner", "Free"))),
        skill("Python", List.of("python"), "Learn Python syntax, functions, collections, modules, and testing basics.", "Build a small script that parses and summarizes structured data.", "A Python project with examples and a README.", "1–2 weeks", List.of(resource("Python Tutorial", "Python.org", "https://docs.python.org/3/tutorial/", "Documentation", "Beginner", "Free"))),
        skill("C++", List.of("c++", "cpp"), "Learn core syntax, functions, classes, standard containers, and memory basics.", "Build a small console program using vectors, maps, and file input.", "A compiled project with clear build instructions.", "2–3 weeks", List.of(resource("C++ tutorial", "LearnCpp", "https://www.learncpp.com/", "Tutorial", "Beginner", "Free"))),
        skill("C#", List.of("c#", "c sharp", ".net", "dotnet"), "Learn C# syntax, types, classes, collections, and the .NET project model.", "Build a small service or console app with a few tested behaviors.", "A runnable .NET project with a short README.", "2–3 weeks", List.of(resource("C# documentation", "Microsoft Learn", "https://learn.microsoft.com/en-us/dotnet/csharp/", "Documentation", "Beginner", "Free"))),
        skill("AWS", List.of("aws", "amazon web services", "cloud computing"), "Learn core cloud concepts, identity, compute, storage, and networking basics.", "Deploy a small app using a low-cost or free-tier setup and document the configuration.", "A deployment diagram and a reproducible deployment guide.", "2–3 weeks", List.of(resource("AWS Skill Builder", "AWS", "https://skillbuilder.aws/", "Learning paths", "Beginner", "Free and paid options"))),
        skill("Linux", List.of("linux", "bash", "shell scripting", "unix"), "Practice filesystem navigation, permissions, processes, pipes, and shell commands.", "Write a setup script and diagnose a small service using logs and process tools.", "A setup script plus a short troubleshooting guide.", "4–7 days", List.of(resource("Linux command line basics", "Ubuntu", "https://ubuntu.com/tutorials/command-line-for-beginners", "Tutorial", "Beginner", "Free"))),
        skill("Communication", List.of("communication skills", "written communication", "stakeholder communication", "cross-functional"), "Practice concise technical updates, questions, and explanation of trade-offs.", "Write a project README and explain one technical choice in plain language.", "A clear README and a short project walkthrough.", "Ongoing", List.of(resource("Technical writing resources", "Google Technical Writing", "https://developers.google.com/tech-writing", "Lessons", "Beginner", "Free")))
    );

    public AnalysisReport analyze(AnalysisRequest request) {
        String job = normalize(request.jobDescription());
        String resume = request.resumeText() == null ? "" : request.resumeText().trim();
        boolean hasResume = !resume.isBlank();
        Map<String, String> self = request.selfAssessment() == null ? Map.of() : request.selfAssessment();
        List<String> notes = new ArrayList<>();
        List<RequirementResult> requirements = new ArrayList<>();
        List<LearningStep> plan = new ArrayList<>();
        double possible = 0;
        double earned = 0;
        int mustCount = 0;
        int preferredCount = 0;
        int index = 0;

        for (Skill skill : SKILLS) {
            String jobEvidence = findEvidence(job, skill.aliases());
            if (jobEvidence == null) continue;
            boolean must = isMustHave(job, jobEvidence, skill.aliases());
            double weight = must ? 3.0 : 1.0;
            if (must) mustCount++; else preferredCount++;
            String selfLevel = normalizeSelfLevel(self.get(skill.name()));
            String resumeEvidence = hasResume ? findEvidence(resume, skill.aliases()) : null;
            String status;
            String label;
            String explanation;
            double credit = 0;
            if (hasResume) {
                if (resumeEvidence != null) {
                    status = "strong"; label = "Evidence found"; explanation = "The resume mentions this skill. Review the excerpt to confirm it reflects the experience you want to show."; credit = 1;
                } else {
                    String adjacent = findAdjacentEvidence(resume, skill.name());
                    if (adjacent != null) {
                        status = "partial"; label = "Related evidence"; explanation = "The resume contains related wording, but doesn’t clearly name this requirement."; resumeEvidence = adjacent; credit = 0.5;
                    } else {
                        status = "missing"; label = "Not found in resume"; explanation = selfLevel.equals("know")
                                ? "Not found in the resume text. You marked yourself comfortable with this skill; consider adding truthful evidence if you have it."
                                : "This requirement wasn’t found in the provided text. That does not tell us whether you know it.";
                    }
                }
                possible += weight; earned += weight * credit;
            } else {
                status = selfLevel.isBlank() ? "unassessed" : "self";
                label = selfLevel.isBlank() ? "Not assessed" : selfLabel(selfLevel);
                explanation = selfLevel.isBlank() ? "No resume was provided. Add your own starting point or use the learning route below." : "This is your self-assessment, not resume-verified evidence.";
            }
            requirements.add(new RequirementResult(skill.name(), must ? "Must-have" : "Preferred", status, label, weight,
                    resumeEvidence == null ? "" : trimEvidence(resumeEvidence), explanation, selfLevel,
                    planResourcesFor(skill)));
            boolean needsLearning = hasResume ? credit < 1 && !selfLevel.equals("know") : !selfLevel.equals("know");
            if (needsLearning) plan.add(toLearningStep(++index, skill));
        }

        if (requirements.isEmpty()) {
            notes.add("We couldn’t identify a supported skill from this job description. Add more of the responsibilities or requirements section, or review the supported skill list in the README.");
        }
        if (hasResume && resume.length() < 120) notes.add("The resume text is very short. The score may miss experience that wasn’t included or extracted.");
        if (requirements.size() > 0 && requirements.size() < 4) notes.add("Only a few supported requirements were found. Review the extracted list before relying on the score.");
        if (!hasResume) notes.add("No resume was provided. There is no resume match score; the learning route is based on role requirements and any self-assessment you add.");
        if (hasResume) notes.add("This is an initial keyword-based analysis. It can miss equivalent wording and cannot verify skill depth. Check every excerpt and requirement.");

        Integer score = hasResume && possible > 0 ? (int) Math.round(earned / possible * 100) : null;
        String scoreLabel = hasResume ? (score == null ? "No supported requirements found" : "Resume evidence match") : "Not scored — no resume";
        String coverage = requirements.size() + " mapped skills";
        String coverageNote = "Skill detection uses a curated vocabulary of common skills. It can miss role-specific requirements or equivalent wording, so review the extracted list.";
        if (!hasResume) coverageNote = "This learning route covers skills detected from the job description. Review the list and mark your own starting point; it is not a resume-based assessment.";
        String title = cleanTitle(request.jobTitle());
        if (title.isBlank()) title = inferTitle(request.jobDescription());
        if (title.isBlank()) title = "Role analysis";

        return new AnalysisReport(UUID.randomUUID().toString(), title, hasResume, score, scoreLabel,
                hasResume ? "Measures how clearly this resume text demonstrates the detected job requirements. It does not estimate hiring odds or your actual ability." : "No resume score is calculated. This view shows role requirements and an optional learning route.",
                coverage, coverageNote, mustCount, preferredCount, requirements, plan, notes);
    }

    private static Skill skill(String name, List<String> aliases, String objective, String practice, String milestone, String time, List<ResourceLink> resources) {
        return new Skill(name, aliases, objective, practice, milestone, time, resources);
    }

    private static LearningStep toLearningStep(int order, Skill skill) {
        return new LearningStep(order, skill.name(), skill.objective(), skill.practice(), skill.milestone(), skill.time(), skill.resources());
    }

    private static List<ResourceLink> planResourcesFor(Skill skill) {
        return skill.resources().isEmpty() ? List.of(resource("Java learning tutorials", "Dev.java", "https://dev.java/learn/", "Tutorials", "Beginner", "Free")) : skill.resources();
    }

    private static String findEvidence(String text, List<String> aliases) {
        if (text == null || text.isBlank()) return null;
        for (String sentence : SENTENCE_SPLIT.split(text)) {
            for (String alias : aliases) {
                Pattern pattern = Pattern.compile(String.format(TOKEN_EDGE.pattern(), Pattern.quote(alias)), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                if (pattern.matcher(sentence).find()) return sentence.trim();
            }
        }
        return null;
    }

    private static String findAdjacentEvidence(String resume, String skill) {
        if (resume.isBlank()) return null;
        List<String> adjacent = switch (skill) {
            case "Spring Boot" -> List.of("backend", "api", "java service", "server-side");
            case "REST APIs" -> List.of("endpoint", "http", "web service", "json api");
            case "SQL", "PostgreSQL", "MySQL" -> List.of("database", "query", "schema", "relational");
            case "Testing" -> List.of("test", "quality", "verification", "junit");
            case "Git" -> List.of("repository", "github", "collaborated", "branch");
            case "Java" -> List.of("spring", "jvm", "backend service");
            default -> List.of();
        };
        for (String sentence : SENTENCE_SPLIT.split(resume)) {
            String lower = sentence.toLowerCase(Locale.ROOT);
            if (adjacent.stream().anyMatch(lower::contains)) return sentence.trim();
        }
        return null;
    }

    private static boolean isMustHave(String job, String evidence, List<String> aliases) {
        boolean requiredEvidence = false;
        Section section = Section.NEUTRAL;

        for (String rawLine : job.split("\\R")) {
            String line = rawLine.replaceFirst("^\\s*[-*•#]+\\s*", "").trim();
            if (line.isEmpty()) continue;
            String lower = line.toLowerCase(Locale.ROOT);

            if (isPreferredHeading(lower)) {
                section = Section.PREFERRED;
            } else if (isRequiredHeading(lower)) {
                section = Section.REQUIRED;
            } else if (isUnclassifiedHeading(line)) {
                section = Section.NEUTRAL;
            }

            if (!containsAnyAlias(line, aliases)) continue;
            if (section == Section.REQUIRED || lower.matches(".*\\b(required|required skill|must|essential|minimum|need to)\\b.*")) {
                requiredEvidence = true;
            }
        }

        if (requiredEvidence) return true;

        // Keep support for descriptions that put the requirement label in the same sentence.
        String lowerEvidence = evidence.toLowerCase(Locale.ROOT);
        return lowerEvidence.matches(".*\\b(required|required skill|must|essential|minimum|need to)\\b.*");
    }

    private enum Section { NEUTRAL, REQUIRED, PREFERRED }

    private static boolean isRequiredHeading(String line) {
        return line.matches(".*\\b(required|requirements|must-have|must have|minimum qualifications|what you need|essential skills)\\b.*");
    }

    private static boolean isPreferredHeading(String line) {
        return line.matches(".*\\b(nice to have|preferred|bonus|desirable)\\b.*");
    }

    private static boolean isUnclassifiedHeading(String line) {
        return line.matches("^[A-Za-z][A-Za-z /&()'’\\-]{1,80}:$");
    }

    private static boolean containsAnyAlias(String text, List<String> aliases) {
        for (String alias : aliases) {
            Pattern pattern = Pattern.compile(String.format(TOKEN_EDGE.pattern(), Pattern.quote(alias)), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            if (pattern.matcher(text).find()) return true;
        }
        return false;
    }

    private static String normalizeSelfLevel(String value) {
        if (value == null) return "";
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "know", "confident", "can demonstrate" -> "know";
            case "learning", "some experience", "practicing" -> "learning";
            case "new", "beginner", "not yet" -> "new";
            default -> "";
        };
    }

    private static String selfLabel(String level) {
        return switch (level) {
            case "know" -> "Self-reported: comfortable";
            case "learning" -> "Self-reported: learning";
            case "new" -> "Self-reported: new to this";
            default -> "Not assessed";
        };
    }

    private static String trimEvidence(String evidence) {
        String normalized = evidence.replaceAll("\\s+", " ").trim();
        return normalized.length() > 240 ? normalized.substring(0, 237) + "…" : normalized;
    }

    private static String cleanTitle(String title) {
        return title == null ? "" : title.replaceAll("[\\r\\n\\t]", " ").trim();
    }

    private static String inferTitle(String jobDescription) {
        for (String line : jobDescription.split("\\R")) {
            String candidate = line.replaceAll("^[#*\\-\\s]+", "").trim();
            if (!candidate.isBlank() && candidate.length() <= 72 && candidate.matches(".*(?i)(developer|engineer|analyst|intern|designer|manager|scientist|administrator|consultant|associate|specialist).*")) return candidate;
        }
        return "";
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFKC).replace('\u00a0', ' ').replace('\u2019', '\'');
    }

    private static List<ResourceLink> javaResources() {
        return List.of(
            resource("Java learning path", "Dev.java", "https://dev.java/learn/", "Official tutorials", "Beginner", "Free"),
            resource("Java tutorial", "GeeksforGeeks", "https://www.geeksforgeeks.org/java/java-tutorial/", "Topic guides", "Beginner", "Free to read"),
            resource("Java Programming: Solving Problems with Software", "Coursera · Duke University", "https://www.coursera.org/learn/java-programming/", "Structured course", "Beginner", "Access terms may vary")
        );
    }

    private static List<ResourceLink> springResources() {
        return List.of(resource("Build a RESTful web service", "Spring", "https://spring.io/guides/gs/rest-service", "Guided tutorial", "Beginner", "Free"));
    }

    private static List<ResourceLink> sqlResources() {
        return List.of(resource("PostgreSQL tutorial", "PostgreSQL", "https://www.postgresql.org/docs/current/tutorial.html", "Official tutorial", "Beginner", "Free"));
    }

    private static ResourceLink resource(String title, String provider, String url, String format, String level, String access) {
        return new ResourceLink(title, provider, url, format, level, access);
    }
}
