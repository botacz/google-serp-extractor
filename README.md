# Google SERP Extractor

Webová aplikace pro získávání organických výsledků vyhledávání Google a jejich export do strukturovaných formátů JSON a CSV.

## Live Demo

https://google-serp-extractor-bdnv.onrender.com/

Aplikace je nasazena na platformě Render. První načtení může být kvůli uspávání bezplatné instance pomalejší.

## Funkcionalita

- Vyhledávání klíčových slov a slovních spojení.
- Získávání organických výsledků prostřednictvím Serper API.
- Zobrazení pozice, názvu, URL a popisu výsledku.
- Export výsledků do JSON a CSV.
- Validace vstupu.
- Omezení počtu požadavků.
- Zpracování chyb externího API.
- Automatizované testy.

## Použité technologie

- Kotlin
- Ktor
- JVM 21
- Gradle
- Kotlinx Serialization
- HTML, CSS a JavaScript
- JUnit 5
- Docker a Docker Compose
- Render

## Architektura

Backend je rozdělen do několika částí:

- `client` – komunikace s externím API.
- `model` – datové modely a DTO.
- `plugins` – serializace, zpracování výjimek a rate limiting.
- `routes` – HTTP endpointy a validace požadavků.

Rozhraní `SearchProvider` odděluje routing od konkrétní implementace poskytovatele výsledků a umožňuje testování bez volání externího API.

## Lokální spuštění pomocí Dockeru

Požadavky:

- Docker
- Docker Compose
- Platný Serper API klíč

Vytvořte soubor `.env` podle `.env.example` a nastavte vlastní API klíč:

```dotenv
SERPER_API_KEY=your_api_key
PORT=8081
```

Spusťte aplikaci:

```bash
docker compose up --build
```

Aplikace bude dostupná na:

http://localhost:8081/

Zastavení aplikace:

```bash
docker compose down
```

## Spuštění testů

Windows:

```powershell
.\gradlew.bat test
```

Linux a macOS:

```bash
./gradlew test
```

Testy využívají falešného poskytovatele výsledků a Ktor MockEngine, takže nepotřebují skutečný API klíč.

## API endpointy

| Metoda | Endpoint | Popis |
|---|---|---|
| GET | `/` | Uživatelské rozhraní |
| GET | `/api/search?q=kotlin` | Organické výsledky vyhledávání |
| GET | `/health` | Kontrola dostupnosti aplikace |

## Ukázka JSON výstupu

```json
[
  {
    "position": 1,
    "title": "Kotlin",
    "url": "https://kotlinlang.org/",
    "snippet": "Programming language"
  }
]
```

## Omezení

Aplikace využívá externí službu Serper API a její dostupné kredity. Rate limiting je implementován v paměti aplikace a jeho stav se při restartu obnovuje.

API klíč není součástí zdrojového kódu ani Docker image.

## Autor

Tomáš Ludwig

Projekt vytvořený v rámci přijímacího zadání společnosti INIZIO.
