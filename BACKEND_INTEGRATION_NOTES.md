# NexusHR Candidate Android — Backend Integration Notes

This file documents the routes and JSON fields currently expected by the Android client. They were read from `network/ApiService.java` and the Gson model classes; they have **not** been verified against the Spring Boot server because no backend source, OpenAPI document, or running backend was included in the uploaded ZIP.

## Android development server address

`ApiClient.java` currently uses `http://10.0.2.2:8080/`, which is the Android Emulator alias for the development computer's localhost. It will not reach the developer computer from a physical phone. For a phone, replace it with the computer's reachable LAN IP and ensure the Spring Boot server listens on the LAN interface and the firewall permits the port. Keep the trailing slash.

## Routes currently declared by the Android app

| Method | Path | Android request / response model |
|---|---|---|
| POST | `/api/auth/register` | `RegisterRequest`: `fullName`, `email`, `password`. Android accepts a successful empty/non-JSON body or parses a JSON `AuthResponse` if one is returned. |
| POST | `/api/auth/login` | `LoginRequest`: `email`, `password`; expects JSON `AuthResponse` containing a JWT in `token`, `accessToken`, `jwt`, or `jwtToken`. |
| GET | `/api/candidate/application-summary` | `ApplicationSummary` |
| GET | `/api/candidate/prep-hub?role=...&level=...` | `PrepHubResponse` |
| GET | `/api/candidate/mcq/questions?role=...&level=...` | `McqQuizResponse` |
| POST | `/api/candidate/practice-attempts` | `McqAttemptRequest`; expects `McqAttemptHistory` or another valid success response matching the current API contract. |
| GET | `/api/candidate/practice-attempts` | JSON list of `McqAttemptHistory` |
| GET | `/api/candidate/mock-interview/questions?role=...&level=...` | `MockInterviewResponse` |
| POST | `/api/candidate/mock-interview/evaluate` | `MockFeedbackRequest`; expects `MockFeedbackResponse` |
| GET | `/api/candidate/interview-schedule` | `InterviewScheduleResponse` |

## Required backend confirmations (Member 1 / Member 3)

1. Confirm every route and HTTP method above against the actual Spring Boot controllers. Change the Android `ApiService` only to match the real controller mappings.
2. Registration must return a 2xx status only after the candidate account is actually created. If registration also logs the candidate in, return a JSON object with a JWT. If it does not issue a token, a successful empty response is supported and the app returns to Login.
3. Login must return a JSON object containing a real signed JWT. Do not return a placeholder token. Recommended fields: `token`, `tokenType`, `userId`, `email`, `fullName`. Current Android aliases also recognize `accessToken`, `jwt`, and `jwtToken` for the token field.
4. Protect candidate routes with JWT authentication and derive candidate identity from the authenticated principal/token. Do not trust `candidateEmail` supplied in the MCQ attempt body as the authority for ownership.
5. Confirm the exact JSON property names and types in every response model. In particular, check nested/list structure for Prep Hub, MCQ questions, interview questions, attempt history, and schedule.
6. For `InterviewScheduleResponse.targetTimestamp`, the Android countdown expects **milliseconds since Unix epoch**. If the backend sends seconds, convert it or change the Android model/logic.
7. Confirm MCQ attempt writes are persisted to the separate `practice_attempts` table and that the GET history endpoint returns only the authenticated candidate's records.
8. Confirm the AI evaluation endpoint returns numeric `score` and the feedback fields consumed by `MockFeedbackResponse`. Voice capture/transcription in this app currently uses Android's on-device/system `SpeechRecognizer`; question playback uses Android `TextToSpeech`. It is not a server-side voice interview implementation.
9. Prep Hub completion checkboxes currently update the in-memory `PrepTopic` objects only. They are not persisted across activity recreation/relaunch and there is no progress API in the current `ApiService`. Member 1 must provide a progress read/write API if progress is required to persist across sessions; otherwise Member 2 can add local persistence.
10. Candidate profile currently displays name/email cached at authentication time. There is no profile-fetch/update API in the current `ApiService`. Provide a candidate profile endpoint if the screen must show live backend profile data.

## Important implementation boundaries

- The app intentionally no longer invents a JWT when login returns no token.
- It no longer shows a fabricated upcoming interview, sample MCQ quiz, sample AI evaluation, or sample MCQ history when those backend calls fail.
- Dashboard and Prep Hub still contain explicitly labelled sample-data fallback behavior in their existing models/UI. Those labels must remain visible so sample data is not mistaken for live records.
- A successful HTTP response alone does not prove database persistence. Confirm persistence from the backend/database logs or API read-back.
