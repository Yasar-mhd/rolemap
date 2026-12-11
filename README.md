# RoleMap

RoleMap compares a job description with resume text and turns detected gaps into a practical learning route. A resume is optional: without one, the app shows role requirements and a learning plan without assigning a zero score.

## Run locally

Requirements: JDK 25 and Maven 3.9+.

From this folder, run:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). To package a runnable jar:

```powershell
mvn -DskipTests package
java -jar target/rolemap-0.1.2.jar
```

## Current features

- Paste a job description and optionally add resume text or upload a `.txt` resume.
- Detect a curated set of common technical and transferable skills.
- Separate must-have and preferred skills using requirement-section context and same-line cues.
- Recognize common testing terms such as “test,” “tests,” and “testing.”
- With resume text, show an explainable weighted evidence score, exact matching excerpts, partial matches, and requirements not found.
- Without resume text, do not calculate a resume score. Show the detected requirements, optional self-assessment, and an ordered learning route.
- Suggest small practice projects and link to curated documentation, tutorials, and courses.
- Copy a report summary; reset analysis by starting a new role map.
- Responsive UI, keyboard-operable controls, reduced-motion support, and accessible status messaging.

## Scoring rules

The score describes how clearly the supplied resume text mentions the detected requirements. Must-have skills receive weight 3; preferred skills receive weight 1. Direct keyword evidence receives full credit, related wording may receive half credit, and skills not found receive no credit. The score is the weighted evidence total divided by the total detected requirement weight. A self-assessment never changes the resume score. It only helps tailor the learning route.

The analyzer uses a curated synonym list and phrase matching; it is not a semantic model and can miss equivalent wording. It does not verify a person’s actual skill, predict hiring outcomes, or evaluate protected characteristics. Review the extracted requirements and evidence before relying on the report.

## Privacy and limitations

The API processes the job description and resume text in memory for the request. This demo does not save the resume, job description, or report on the server. The text is sent to whichever RoleMap server is running; with a local run, that server is on your computer. A hosted deployment would receive the text and needs an explicit privacy notice, transport security, access controls, and a deletion/retention policy before being used with real resumes.

The upload control currently accepts plain-text `.txt` resumes; PDF and DOCX extraction are not included yet. No account system, cloud sync, AI provider, or job-board integration is included. Resource links are curated examples; course access and availability can change.

## Project structure

```text
src/main/java/app/rolemap/
  api/       Request and response models, REST controller, API errors
  service/   Requirement detection, scoring, and learning-route rules
src/main/resources/static/
  index.html Responsive RoleMap interface
  styles.css Visual system, responsive states, and reduced motion
  app.js     Form handling and API integration
```

## API

- `GET /api/health` returns a simple service status.
- `POST /api/analyze` accepts JSON with `jobTitle`, `jobDescription`, optional `resumeText`, and optional `selfAssessment` keyed by skill name.

The initial frontend and API are intentionally stateless. Planned next work includes PDF/DOCX parsing, a broader role-specific skill catalog, user accounts with saved analyses, database persistence with explicit consent, automated tests, deployment automation, and resource-catalog review tooling.
