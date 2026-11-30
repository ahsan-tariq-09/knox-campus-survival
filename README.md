# Knox Campus Survival

Make it through the term at Knox College. Explore the campus, complete daily goals, and balance your grades, money, and stress as unexpected events change your plans.

## Play on your computer

Playing from a desktop release takes Java 21 and the launch instructions included in the release ZIP. To play from source, install a Java 21 JDK, open a terminal in this project folder, and start the game server. Leave that terminal open while you play. [Download JDK 21](https://adoptium.net/temurin/releases/?version=21)

| System | Start the server | Start the game in a second terminal |
| --- | --- | --- |
| Windows | `.\gradlew.bat runServer` | `.\gradlew.bat runClient` |
| macOS or Linux | `sh ./gradlew runServer` | `sh ./gradlew runClient` |

Enter a player name, select a difficulty, and click **Start**. Click a building on the map to see its actions. Keep an eye on your daily goal and use **End Day** when you're ready to move on.

The Gradle wrapper downloads build dependencies on the first run. The desktop client connects to the local server at `http://localhost:8080/api`. Saved games are written to a `saved-games/` folder by the server. The leaderboard lasts for the current server run.

## Live API demo

The Spring Boot server is hosted on Render.

- **API base URL** `https://knox-campus-survival-api.onrender.com/api`
- **Example request** [GET /api/locations](https://knox-campus-survival-api.onrender.com/api/locations) returns the campus locations.

## Build and test

Run `.\gradlew.bat build` on Windows or `sh ./gradlew build` on macOS or Linux. The build compiles both modules and runs the server tests.

- `client/` contains the Java Swing game window and campus map.
- `server/` contains the Spring Boot API, game rules, save and load logic, and leaderboard.

## Publish on GitHub

Create a GitHub repository and commit the contents of this project folder at its root. Keep the Gradle wrapper, including `gradle/wrapper/gradle-wrapper.jar`. Git ignores build outputs, editor settings, and local saves. To share the desktop build, attach `knox-campus-survival-desktop.zip` to a GitHub Release.

## Deploy the API on Render

The Render service hosts the Spring Boot API. The playable interface runs on each player's computer with their own local server. Browser play needs a web interface.

1. In Render, select **New → Blueprint** and connect your GitHub repository. Render reads the root `render.yaml` and builds the Spring Boot server using the `Dockerfile`.
2. Deploy the listed service. Once it is live, open `/api/locations` on its Render URL. A JSON list of campus locations confirms that the server is responding.

The Blueprint uses Render's free plan for a demo. Render can spin the service down when it is idle. Restarts clear active games, the in-memory leaderboard, and save files on the free service. The API has no player accounts. [Render Blueprints](https://render.com/docs/infrastructure-as-code) · [Free service limits](https://render.com/docs/free)

### Test the container locally

```text
docker build -t knox-campus-survival .
docker run --rm -p 127.0.0.1:8080:8080 knox-campus-survival
```

Open `http://localhost:8080/api/locations` to confirm that the server is running, then start the desktop client in a second terminal to play against it.
