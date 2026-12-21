# Urlaubsplaner – Backend

![Backend-Tests](https://github.com/edanurakgun/webtechnologien-backend/actions/workflows/gradle.yml/badge.svg)

Unser Urlaubsplaner ist eine Web-Anwendung, mit der Nutzer ihre Reisen mit Ziel, Zeitraum und Status anlegen und verwalten sowie Orte und Aktivitäten dazu zuordnen können.

Dieses Repo enthält das REST-Backend für den Urlaubsplaner. Es speichert die Reisen in einer PostgreSQL-Datenbank und stellt sie dem [Frontend](https://github.com/YuliyaChtcherbo/webtechnologien-frontend) zur Verfügung.

- **App:** https://webtechnologien-frontend-561z.onrender.com
- **Backend auf Render:** https://webtechnologien-backend-kwv1.onrender.com

Wie man die App benutzt, steht in der [README des Frontends](https://github.com/YuliyaChtcherbo/webtechnologien-frontend#so-benutzt-du-die-app).

## Schnittstelle (REST API)

| Methode | Pfad                          | Beschreibung                                                         |
| ------- | ----------------------------- | -------------------------------------------------------------------- |
| GET     | `/`                           | Statusmeldung „Urlaubsplaner-Backend ist bereit“                     |
| GET     | `/travellings?owner=<E-Mail>` | eigene Reisen dieser Person und alle öffentlichen Reisen             |
| GET     | `/travellings/{id}`           | eine Reise; 404, wenn es sie nicht gibt, 400 bei einer ungültigen id |
| POST    | `/travellings`                | neue Reise speichern (JSON, siehe Beispiel)                          |
| DELETE  | `/travellings/{id}`           | Reise löschen; 204 bei Erfolg, 404, wenn es sie nicht gibt           |

Beispiel für eine neue Reise:

```json
{
  "ziel": "Lissabon",
  "startDatum": "01.04.2027",
  "endDatum": "05.04.2027",
  "status": false,
  "oeffentlich": true,
  "owner": "lina@example.com",
  "ownerName": "Lina Beispiel"
}
```

`status` steht für erledigt (`true`) oder geplant (`false`). `owner` ist die E-Mail-Adresse aus Okta, `ownerName` der Name für die Anzeige.

## Aufbau

Alle Klassen liegen im Paket `htw.berlin.webtech.urlaubsplaner`:

| Klasse                     | Aufgabe                                              |
| -------------------------- | ---------------------------------------------------- |
| `TravelController`         | nimmt die HTTP-Anfragen an                           |
| `TravelService`            | Logik, zum Beispiel welche Reisen jemand sehen darf  |
| `TravelRepository`         | Datenbankzugriff über Spring Data JPA                |
| `Travelling`               | Entity: eine Reise in der Tabelle `travelling`       |
| `WebConfig`                | CORS: erlaubt Anfragen nur von den Frontend-Adressen |
| `UrlaubsplanerApplication` | startet die Anwendung                                |

## Technik

Java 25, Spring Boot 4.1 (Web MVC, Spring Data JPA), PostgreSQL bei Render, H2 für die Tests, Gradle.

## Lokal starten

Die Zugangsdaten zur Datenbank stehen nicht im Code, sondern kommen aus Umgebungsvariablen:

| Variable                 | Inhalt                                |
| ------------------------ | ------------------------------------- |
| `JDBC_DATABASE_URL`      | JDBC-Adresse der PostgreSQL-Datenbank |
| `JDBC_DATABASE_USERNAME` | Benutzername                          |
| `JDBC_DATABASE_PASSWORD` | Passwort                              |

In IntelliJ trägst du sie in der Run-Konfiguration von `UrlaubsplanerApplication` unter **Environment variables** ein. Im Terminal geht es so:

```sh
export JDBC_DATABASE_URL="jdbc:postgresql://<host>:5432/<datenbank>"
export JDBC_DATABASE_USERNAME="<benutzer>"
export JDBC_DATABASE_PASSWORD="<passwort>"
./gradlew bootRun
```

Das Backend läuft dann auf http://localhost:8080.

## Tests

```sh
./gradlew test
```

Die Tests brauchen keine Zugangsdaten: `src/test/resources/application.properties` ersetzt die Datenbank durch H2 im Arbeitsspeicher. Bei jedem Push auf `main` laufen sie automatisch auf GitHub (`.github/workflows/gradle.yml`) und außerdem beim Bauen auf Render.

## Deployment

Render baut das Backend mit dem `Dockerfile`, also mit Gradle-Build inklusive Tests. Die drei Umgebungsvariablen für die Datenbank sind in den Einstellungen des Dienstes bei Render hinterlegt.
