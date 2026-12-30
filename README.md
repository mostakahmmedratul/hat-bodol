<h1 align="center">Hat-bodol · হাত বদল</h1>
<p align="center">Trade items directly with other people.</p>
<p align="center"><code>Java 21</code> · <code>Vaadin Flow</code> · <code>H2</code> · <code>PostgreSQL</code></p>

I built Hat-bodol because I wanted to swap things I no longer use for things I need. List an item, negotiate an offer and confirm the handover together.

## Run locally

```sh
mvn -Pproduction clean package
java -jar target/hat-bodol-1.0.0-SNAPSHOT.jar
```

Use JDK 21 and Maven 3.9+. Vaadin can install Node.js for the frontend build. Open [localhost:8080](http://localhost:8080) and create two accounts to try a trade. Local data stays in `data/`.

[API](API.md) · [Demo setup](docs/ONLINE-DEMO-DEPLOYMENT.md) · [Launch checklist](docs/LAUNCH-CHECKLIST.md)
